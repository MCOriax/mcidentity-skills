package io.github.mcoriax.mcidentityskill.common.central;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.mcoriax.mcidentityskill.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskill.api.model.SkillType;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Central server implementation of the skill persistence contract.
 *
 * <p>Instead of opening a database connection, every operation is a JSON call to
 * the MCIdentity central REST server, which owns equipped-skill data for the
 * whole network. A single pooled {@link HttpClient} with keep-alive connections is
 * reused for all requests, and every call stays fully asynchronous, so the game
 * thread is never blocked.</p>
 *
 * <p>Failure semantics mirror the database backends: reads resolve to their
 * neutral fallback and writes complete normally after logging, while
 * {@link #initializeSchema()} completes exceptionally so callers can retry.</p>
 */
public class MCIdentitySkillCentralServer implements IMCIdentitySkillDB {

    /**
     * Logger for transport and protocol failures.
     */
    private static final Logger LOGGER = Logger.getLogger(MCIdentitySkillCentralServer.class.getName());

    /**
     * JSON codec configured to keep explicit nulls, which the API uses to clear
     * a slot.
     */
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    /**
     * Shared HTTP client holding the connection pool for all requests.
     */
    private final HttpClient client;

    /**
     * Base URI of the central server, without a trailing slash.
     */
    private final URI baseUri;

    /**
     * Value of the Authorization header sent with every request.
     */
    private final String authHeader;

    /**
     * Per-request timeout.
     */
    private final Duration timeout;

    /**
     * Creates a client for the given central server.
     * @param baseUrl The base URL of the central server, e.g. {@code https://server.com}.
     * @param token The bearer token matching the server's read-write credential.
     * @param timeoutSeconds The connect and request timeout in seconds.
     */
    public MCIdentitySkillCentralServer(String baseUrl, String token, int timeoutSeconds) {
        this.baseUri = URI.create(baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl);
        this.authHeader = "Bearer " + token;
        this.timeout = Duration.ofSeconds(timeoutSeconds);
        // Redirects are never followed so the bearer token can only ever be
        // sent to the configured host.
        this.client = HttpClient.newBuilder()
                .connectTimeout(this.timeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        HttpRequest request = HttpRequest.newBuilder(baseUri.resolve(baseUri.getPath() + "/health"))
                .timeout(timeout)
                .GET()
                .build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() != 200) {
                        throw new IllegalStateException(
                                "Central server health check failed with status " + response.statusCode());
                    }
                });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> createSkill(String systemCode, String displayName, String item) {
        JsonObject body = new JsonObject();
        body.addProperty("systemCode", systemCode);
        body.addProperty("displayName", displayName);
        body.addProperty("item", item);
        return write("POST", "/v1/skills", body);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Collection<SkillType>> getSkills() {
        return read("/v1/skills", Collections.emptyList(), json -> {
            List<SkillType> skills = new ArrayList<>();
            for (JsonElement element : json.getAsJsonArray()) {
                JsonObject o = element.getAsJsonObject();
                String code = o.get("systemCode").getAsString();
                String name = o.get("displayName").getAsString();
                String item = o.has("item") && !o.get("item").isJsonNull()
                        ? o.get("item").getAsString() : null;
                skills.add(new SkillType() {
                    @Override public String getSystemCode() { return code; }
                    @Override public String getDisplayName() { return name; }
                    @Override public String getItem() { return item; }
                });
            }
            return skills;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Map<Integer, String>> getEquippedSkills(UUID identityUuid) {
        return read("/v1/identities/" + identityUuid + "/skills", Collections.emptyMap(), json -> {
            Map<Integer, String> slots = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject().entrySet()) {
                slots.put(Integer.valueOf(entry.getKey()), entry.getValue().getAsString());
            }
            return slots;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> setEquippedSkill(UUID identityUuid, int slot, String skillItem) {
        JsonObject body = new JsonObject();
        // Sent as an explicit null when clearing, which is why the codec keeps
        // nulls rather than omitting the field.
        body.addProperty("skillItem", skillItem);
        return write("PUT", "/v1/identities/" + identityUuid + "/skills/" + slot, body);
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        // The HttpClient owns only daemon threads and needs no explicit close.
    }

    // --- Internal helpers ---

    /**
     * Builds and sends a request.
     * @param method The HTTP method.
     * @param path The API path.
     * @param body The JSON body, or null for a bodyless request.
     * @return A future with the raw HTTP response.
     */
    private CompletableFuture<HttpResponse<String>> send(String method, String path, JsonObject body) {
        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(GSON.toJson(body));
        HttpRequest request = HttpRequest.newBuilder(baseUri.resolve(baseUri.getPath() + path))
                .timeout(timeout)
                .header("Authorization", authHeader)
                .header("Content-Type", "application/json")
                .method(method, publisher)
                .build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Runs a write call, logging any transport or protocol failure without
     * failing the returned future.
     * @param method The HTTP method.
     * @param path The API path.
     * @param body The JSON body.
     * @return A future that completes when the write finishes.
     */
    private CompletableFuture<Void> write(String method, String path, JsonObject body) {
        return send(method, path, body)
                .thenAccept(response -> {
                    if (response.statusCode() / 100 != 2) {
                        LOGGER.warning(() -> method + " " + path
                                + " failed with status " + response.statusCode());
                    }
                })
                .exceptionally(ex -> {
                    LOGGER.log(Level.WARNING, ex, () -> method + " " + path + " failed");
                    return null;
                });
    }

    /**
     * Runs a read call and parses the JSON payload, resolving to the given
     * fallback on 404, any other non-2xx status, or a transport failure.
     * @param path The API path.
     * @param fallback The neutral value used when the read fails.
     * @param parser Converts the response JSON into the result.
     * @param <T> The result type.
     * @return A future with the parsed result or the fallback.
     */
    @SuppressWarnings("unchecked")
    private <T> CompletableFuture<T> read(String path, Object fallback, Function<JsonElement, T> parser) {
        return send("GET", path, null)
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        return parser.apply(JsonParser.parseString(response.body()));
                    }
                    if (response.statusCode() != 404) {
                        LOGGER.warning(() -> "GET " + path
                                + " failed with status " + response.statusCode());
                    }
                    return (T) fallback;
                })
                .exceptionally(ex -> {
                    LOGGER.log(Level.WARNING, ex, () -> "GET " + path + " failed");
                    return (T) fallback;
                });
    }
}
