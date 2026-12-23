package io.github.mcoriax.mcidentityskill.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.mcoriax.mcidentity.common.central.CentralStorageClient;
import io.github.mcoriax.mcidentityskill.api.db.IMCIdentitySkillDB;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Storage on the MCIdentity central REST server, so a whole network shares one
 * set of equipped skills.
 */
public class MCIdentitySkillCentralServer implements IMCIdentitySkillDB {

    private final CentralStorageClient http;

    /**
     * Creates the client.
     *
     * @param baseUrl        The base URL of the central server.
     * @param token          The bearer token.
     * @param timeoutSeconds The timeout of a request in seconds.
     * @throws IllegalArgumentException If the URL is not http or https.
     */
    public MCIdentitySkillCentralServer(String baseUrl, String token, int timeoutSeconds) {
        this.http = new CentralStorageClient(baseUrl, token, timeoutSeconds);
    }

    @Override
    public CompletableFuture<Void> initializeSchema() {
        return http.checkHealth();
    }

    @Override
    public CompletableFuture<Map<Integer, String>> getEquippedSkills(UUID playerUuid) {
        return http.read(slots(playerUuid), Collections.emptyMap(), json -> {
            Map<Integer, String> slots = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject().entrySet()) {
                slots.put(Integer.valueOf(entry.getKey()), entry.getValue().getAsString());
            }
            return slots;
        });
    }

    @Override
    public CompletableFuture<Void> setEquippedSkill(UUID playerUuid, int slot, String skillItem) {
        JsonObject body = new JsonObject();
        // An explicit null clears the slot.
        body.addProperty("skillItem", skillItem);
        return http.write("PUT", slots(playerUuid) + "/" + slot, body);
    }

    @Override
    public void shutdown() {
        http.close();
    }

    private static String slots(UUID playerUuid) {
        return "/v1/identities/" + playerUuid + "/skills";
    }
}
