package com.fincarefrontend.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.accounts.Account;
import com.fincarefrontend.transfers.TransferService;
import com.fincarefrontend.transfers.Transfer;
import com.sun.net.httpserver.HttpServer;

import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BankApiTest {

    @Test
    void usesBearerTokenAndSurfacesBankErrors() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);

        server.createContext("/api/accounts", exchange -> {
            boolean allowed = "Bearer test".equals(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] body = (allowed ? "[]" : "{\"message\":\"Sign in again\"}")
                    .getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(allowed ? 200 : 401, body.length);
            try (var stream = exchange.getResponseBody()) {
                stream.write(body);
            }
        });
        server.start();

        try {
            var api = new BankApi("http://127.0.0.1:" + server.getAddress().getPort());
            var failure = assertThrows(ApiException.class, () -> api.get("accounts", Account.class));

            assertEquals(401, failure.status());
            assertEquals("Sign in again", failure.getMessage());

            api.token = "test";
            assertTrue(api.getList("accounts", Account.class).isEmpty());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void sendsTransferAndDepositToExpectedRoutes() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var received = new java.util.concurrent.LinkedBlockingQueue<String>();

        server.createContext("/api/", exchange -> {
            received.add(exchange.getRequestMethod() + " " + exchange.getRequestURI());
            received.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            exchange.sendResponseHeaders(200, 2);

            try (var output = exchange.getResponseBody()) {
                output.write("{}".getBytes(StandardCharsets.UTF_8));
            }
        });
        server.start();

        try {
            var client = new BankApi("http://127.0.0.1:" + server.getAddress().getPort());

            client.request("PATCH", "accounts/9/activate", null, JsonNode.class);
            assertEquals("PATCH /api/accounts/9/activate", received.remove());
            assertEquals("", received.remove());

            client.request("POST", "transfers", java.util.Map.of("senderAccountId", 1,
                    "recipientAccountId", 9, "sourceAmount", new BigDecimal("12.34")), JsonNode.class);
            assertEquals("POST /api/transfers", received.remove());

            var body = new com.fasterxml.jackson.databind.ObjectMapper().readTree(received.remove());

            assertEquals(9, body.path("recipientAccountId").asLong());
            assertEquals("12.34", body.path("sourceAmount").asText());

            new TransferService(client)
                    .deposit(new TransferService.DepositRequest(4L, new BigDecimal("50.00")), 2);

            assertEquals("POST /api/transfers/deposit?adminAccountId=2", received.remove());

            var deposit = new com.fasterxml.jackson.databind.ObjectMapper().readTree(received.remove());

            assertEquals(4, deposit.path("recipientAccountId").asLong());
            assertEquals(0, deposit.path("amount").decimalValue().compareTo(new BigDecimal("50.00")));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void readsIsoTimestampsFromResponses() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);

        server.createContext("/api/transfers/account/10", exchange -> {
            byte[] body = ("[{\"id\":1,\"type\":\"TRANSFER\",\"senderAccountId\":10,"
                    + "\"recipientAccountId\":11,\"sourceAmount\":12.34,"
                    + "\"destinationAmount\":12.34,\"status\":\"COMPLETED\","
                    + "\"createdAt\":\"2026-12-13T21:30:59.864Z\"}]").getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);

            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });

        server.start();

        try {
            var api = new BankApi("http://127.0.0.1:" + server.getAddress().getPort());
            var history = api.getList("transfers/account/10", Transfer.class);

            assertEquals(1, history.size());
            assertEquals(Instant.parse("2026-12-13T21:30:59.864Z"), history.getFirst().createdAt());
        } finally {
            server.stop(0);
        }
    }
}
