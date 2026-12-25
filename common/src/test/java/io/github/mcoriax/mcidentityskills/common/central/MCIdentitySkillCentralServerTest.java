package io.github.mcoriax.mcidentityskills.common.central;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercises {@link MCIdentitySkillCentralServer} against a stub HTTP server,
 * verifying the request lines, JSON payloads and response parsing of the
 * skill endpoints. The transport itself is covered by the core plugin's tests.
 */
class MCIdentitySkillCentralServerTest {

    /**
     * One request captured by the stub server.
     * @param method The HTTP method.
     * @param path The request path.
     * @param body The request body.
     */
    record CapturedRequest(String method, String path, String body) {}

    /**
     * The stub server standing in for the central server.
     */
    private HttpServer server;

    /**
     * Requests received by the stub server, in arrival order.
     */
    private final ConcurrentLinkedQueue<CapturedRequest> requests = new ConcurrentLinkedQueue<>();

    /**
     * Whether the stub answers every request with 400.
     */
    private volatile boolean refuse;

    /**
     * The code of the 409 the stub answers a PUT with, or null for success.
     */
    private volatile String conflict;

    /**
     * Client under test, pointed at the stub server.
     */
    private MCIdentitySkillCentralServer client;

    /**
     * Starts a stub that records each request and answers the read paths.
     * @throws IOException If the stub cannot bind.
     */
    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String path = exchange.getRequestURI().getPath();
            requests.add(new CapturedRequest(exchange.getRequestMethod(), path, body));
            String response = respond(exchange.getRequestMethod(), path);
            boolean refused = conflict != null && exchange.getRequestMethod().equals("PUT");
            if (refused) {
                response = "{\"code\":\"" + conflict + "\"}";
            }
            int status = refused ? 409 : refuse ? 400 : path.equals("/health") || !response.isEmpty() ? 200 : 204;
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, status == 204 ? -1 : bytes.length);
            if (status != 204) {
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
            }
            exchange.close();
        });
        server.start();
        client = new MCIdentitySkillCentralServer("http://127.0.0.1:" + server.getAddress().getPort(), "secret", 5);
    }

    /**
     * Answers the stub's read paths.
     * @param method The HTTP method.
     * @param path The request path.
     * @return The JSON response body, empty for writes.
     */
    private static String respond(String method, String path) {
        return path.endsWith("/skills") && method.equals("GET") ? "{\"1\":\"U0tJTEw=\"}" : "";
    }

    /**
     * Stops the stub.
     */
    @AfterEach
    void tearDown() {
        client.shutdown();
        server.stop(0);
    }

    /**
     * The schema check is the health probe.
     * @throws Exception On a transport failure.
     */
    @Test
    void initializeSchemaChecksHealth() throws Exception {
        client.initializeSchema().get();
        assertEquals("/health", requests.peek().path());
    }

    /**
     * Returns the first captured request with the given method.
     * @param method The HTTP method.
     * @return The captured request.
     */
    private CapturedRequest first(String method) {
        return requests.stream().filter(r -> r.method().equals(method)).findFirst().orElseThrow();
    }

    /**
     * Equipped skills round-trip through the slot endpoints.
     * @throws Exception On a transport failure.
     */
    @Test
    void equippedSkillsUseTheSlotEndpoints() throws Exception {
        UUID identity = UUID.randomUUID();
        assertEquals(Map.of(1, "U0tJTEw="), client.getEquippedSkills(identity).get());

        assertEquals(EquipResult.EQUIPPED, client.equipSkill(identity, 2, "dash", "U0tJTEwy").get());
        CapturedRequest put = first("PUT");
        assertEquals("/v1/identities/" + identity + "/skills/2", put.path());
        JsonObject body = JsonParser.parseString(put.body()).getAsJsonObject();
        assertEquals("U0tJTEwy", body.get("skillItem").getAsString());
        assertEquals("dash", body.get("skill_code").getAsString());
        assertTrue(body.get("expect_empty").getAsBoolean());
    }

    /**
     * The server decides whether the slot is free and the skill is not held yet.
     * @throws Exception On a transport failure.
     */
    @Test
    void conflictsNameTheReason() throws Exception {
        conflict = "slot_taken";
        assertEquals(EquipResult.SLOT_OCCUPIED, client.equipSkill(UUID.randomUUID(), 1, "dash", "U0tJTEwy").get());
        conflict = "already_equipped";
        assertEquals(EquipResult.DUPLICATE_SKILL, client.equipSkill(UUID.randomUUID(), 1, "dash", "U0tJTEwy").get());
    }

    /**
     * A refused request reaches the caller instead of looking like an answer.
     */
    @Test
    void refusedRequestsFail() {
        refuse = true;
        assertThrows(ExecutionException.class, () -> client.getEquippedSkills(UUID.randomUUID()).get());
        assertThrows(ExecutionException.class, () -> client.equipSkill(UUID.randomUUID(), 2, "dash", "U0tJTEwy").get());
    }
}
