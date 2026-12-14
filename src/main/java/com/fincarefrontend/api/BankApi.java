package com.fincarefrontend.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.Reader;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.Properties;
import java.util.List;
import java.util.ArrayList;

public final class BankApi {
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build();
    private final ObjectMapper json = new ObjectMapper().enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
    private final String base;
    public volatile String token;

    public BankApi() {
        this(configuredBase());
    }

    BankApi(String address) {
        base = address.replaceAll("/+$", "");
    }

    private static String configuredBase() {
        Properties config = new Properties();
        if (Files.exists(Path.of(".env"))) {
            try (Reader reader = Files.newBufferedReader(Path.of(".env"))) {
                config.load(reader);
            } catch (Exception e) {
                throw new IllegalStateException("Cannot read .env", e);
            }
        }
        return System.getenv().getOrDefault("FINCARE_API_URL", config.getProperty("FINCARE_API_URL", "http://localhost:8080")).replaceAll("/+$", "");
    }

    public static final class Failure extends IllegalStateException {
        public final int status;

        Failure(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    public static List<JsonNode> rows(JsonNode array) {
        var list = new ArrayList<JsonNode>();
        array.forEach(list::add);
        return List.copyOf(list);
    }

    public JsonNode get(String path) throws Exception {
        return request("GET", path, null);
    }

    public JsonNode request(String method, String path, Object body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create(base + "/api/" + path)).timeout(Duration.ofSeconds(18));
        if (token != null) builder.header("Authorization", "Bearer " + token);
        var payload = body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body));
        var response = http.send(builder.header("Content-Type", "application/json").method(method, payload).build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) {
            String message = "Bank returned HTTP " + response.statusCode();
            try {
                message = json.readTree(response.body()).path("message").asText(message);
            } catch (Exception ignored) {
                // A reverse proxy may return HTML instead of the bank's JSON error.
            }
            throw new Failure(response.statusCode(), message);
        }
        return json.readTree(response.body());
    }
}
