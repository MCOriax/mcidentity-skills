package io.github.mcoriax.mcidentityskill.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.mcoriax.mcidentity.common.central.CentralHttpClient;
import io.github.mcoriax.mcidentityskill.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskill.api.model.SkillType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Central server implementation of the skill persistence contract.
 *
 * <p>Instead of opening a database connection, every operation is a JSON call to
 * the MCIdentity central REST server, which owns equipped-skill data for the
 * whole network. A single pooled {@link CentralHttpClient} with keep-alive connections is
 * reused for all requests, and every call stays fully asynchronous, so the game
 * thread is never blocked.</p>
 *
 * <p>Failure semantics mirror the database backends: reads resolve to their
 * neutral fallback and writes complete normally after logging, while
 * {@link #initializeSchema()} completes exceptionally so callers can retry.</p>
 */
public class MCIdentitySkillCentralServer implements IMCIdentitySkillDB {

    /**
     * Transport shared with the core plugin and the other add-ons.
     */
    private final CentralHttpClient http;

    /**
     * Creates a client for the given central server.
     * @param baseUrl The base URL of the central server, e.g. {@code https://server.com}.
     * @param token The bearer token matching the server's read-write credential.
     * @param timeoutSeconds The connect and request timeout in seconds.
     */
    public MCIdentitySkillCentralServer(String baseUrl, String token, int timeoutSeconds) {
        this.http = new CentralHttpClient(baseUrl, token, timeoutSeconds);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return http.checkHealth();
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> createSkill(String systemCode, String displayName, String item) {
        JsonObject body = new JsonObject();
        body.addProperty("systemCode", systemCode);
        body.addProperty("displayName", displayName);
        body.addProperty("item", item);
        return http.write("POST", "/v1/skills", body);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Collection<SkillType>> getSkills() {
        return http.read("/v1/skills", Collections.emptyList(), json -> {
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
        return http.read("/v1/identities/" + identityUuid + "/skills", Collections.emptyMap(), json -> {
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
        return http.write("PUT", "/v1/identities/" + identityUuid + "/skills/" + slot, body);
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        // The pooled HttpClient owns only daemon threads and needs no explicit close.
    }

}
