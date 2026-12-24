package io.github.mcoriax.mcidentityskills.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.mcoriax.mcidentity.common.central.CentralStorageClient;
import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;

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
        return send("GET", slots(playerUuid), null).thenApply(reply -> {
            Map<Integer, String> slots = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry
                    : JsonParser.parseString(reply).getAsJsonObject().entrySet()) {
                slots.put(Integer.valueOf(entry.getKey()), entry.getValue().getAsString());
            }
            return slots;
        });
    }

    /**
     * {@inheritDoc}
     *
     * <p>The server has no "only when free" request, so the slot is read first. Two
     * game servers equipping the same player at the same moment are not told apart.</p>
     */
    @Override
    public CompletableFuture<Boolean> equipSkill(UUID playerUuid, int slot, String skillItem) {
        return getEquippedSkills(playerUuid).thenCompose(equipped -> {
            if (equipped.containsKey(slot)) {
                return CompletableFuture.completedFuture(false);
            }
            JsonObject body = new JsonObject();
            body.addProperty("skillItem", skillItem);
            return send("PUT", slots(playerUuid) + "/" + slot, body).thenApply(ignored -> true);
        });
    }

    /** Fails on a refused request, unlike the client's own read and write, which only log it. */
    private CompletableFuture<String> send(String method, String path, JsonObject body) {
        return http.send(method, path, body).thenApply(response -> {
            if (response.statusCode() / 100 != 2) {
                throw new IllegalStateException(method + " " + path + " answered HTTP " + response.statusCode());
            }
            return response.body();
        });
    }

    @Override
    public void shutdown() {
        http.close();
    }

    private static String slots(UUID playerUuid) {
        return "/v1/identities/" + playerUuid + "/skills";
    }
}
