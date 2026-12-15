package com.fincarefrontend.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;

import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class BankApi {
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build();
    private final ObjectMapper json = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .setSerializationInclusion(JsonInclude.Include.NON_NULL)
            .registerModule(new SimpleModule().addDeserializer(Instant.class, new JsonDeserializer<>() {
                @Override
                public Instant deserialize(JsonParser parser, DeserializationContext context) throws IOException {
                    String value = parser.getText();
                    return value == null || value.isBlank() ? null : Instant.parse(value);
                }
            }));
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
            } catch (Exception error) {
                throw new IllegalStateException("Cannot read .env", error);
            }
        }

        return System.getenv().getOrDefault("FINCARE_API_URL",
                config.getProperty("FINCARE_API_URL", "http://localhost:8080"))
                .replaceAll("/+$", "");
    }

    public <T> T get(String path, Class<T> type) throws Exception {
        return read(send("GET", path, null), type);
    }

    public <T> List<T> getList(String path, Class<T> type) throws Exception {
        JsonNode array = send("GET", path, null);

        if (array == null || !array.isArray())
            throw new ApiException(500, "Invalid list response");

        List<T> result = new ArrayList<>();

        for (JsonNode item : array)
            result.add(read(item, type));

        return List.copyOf(result);
    }

    public <T> T request(String method, String path, Object body, Class<T> type) throws Exception {
        return read(send(method, path, body), type);
    }

    private <T> T read(JsonNode node, Class<T> type) throws Exception {
        return json.treeToValue(node, type);
    }

    private JsonNode send(String method, String path, Object body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create(base + "/api/" + path)).timeout(Duration.ofSeconds(18));

        if (token != null) builder.header("Authorization", "Bearer " + token);

        var payload = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body));
        var response = http.send(builder.header("Content-Type", "application/json")
                .method(method, payload).build(), HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() / 100 != 2) {
            String message = "Bank returned HTTP " + response.statusCode();
            try {
                message = json.readTree(response.body()).path("message").asText(message);
            } catch (Exception ignored) {
            }
            throw new ApiException(response.statusCode(), message);
        }
        return json.readTree(response.body());
    }
}
