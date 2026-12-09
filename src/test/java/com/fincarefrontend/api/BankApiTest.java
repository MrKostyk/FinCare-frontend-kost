package com.fincarefrontend.api;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankApiTest {
    @Test void usesBearerTokenAndSurfacesBankErrors() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/accounts", exchange -> {
            boolean allowed = "Bearer test".equals(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] body = (allowed ? "[]" : "{\"message\":\"Sign in again\"}").getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(allowed ? 200 : 401, body.length);
            try (var stream = exchange.getResponseBody()) { stream.write(body); }
        });
        server.start();
        try {
            var api = new BankApi("http://127.0.0.1:" + server.getAddress().getPort());
            assertEquals("Sign in again", assertThrows(IllegalStateException.class, () -> api.get("accounts")).getMessage());
            api.token = "test";
            assertTrue(api.get("accounts").isArray());
        } finally {
            server.stop(0);
        }
    }
}
