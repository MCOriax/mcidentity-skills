package io.github.mcoriax.mcidentityskills.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.mcoriax.mcidentity.common.central.CentralStorageClient;
import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskills.api.model.EquipResult;

import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Storage on the MCIdentity central REST server, so a whole network shares one
 * set of equipped skills.
 */
public class MCIdentitySkillCentralServer implements IMCIdentitySkillDB {

    private static final int CONFLICT = 409;

    private final CentralStorageClient http;

    /**
     * Creates the client.
     *
     * @param baseUrl        The base URL of the central server.
     * @param token          An issued {@code mcc_} key, or the master key.
     * @param timeoutSeconds The timeout of a request in seconds.
     * @throws IllegalArgumentException If the URL is not https, except http to this machine.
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
        return http.send("GET", slots(playerUuid), null).thenApply(response -> {
            requireSuccess("GET", slots(playerUuid), response);
            Map<Integer, String> slots = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry
                    : JsonParser.parseString(response.body()).getAsJsonObject().entrySet()) {
                slots.put(Integer.valueOf(entry.getKey()), entry.getValue().getAsString());
            }
            return slots;
        });
    }

    @Override
    public CompletableFuture<EquipResult> equipSkill(UUID playerUuid, int slot, String skillCode, String skillItem) {
        JsonObject body = new JsonObject();
        body.addProperty("skillItem", skillItem);
        body.addProperty("skill_code", skillCode);
        body.addProperty("expect_empty", true);
        String path = slots(playerUuid) + "/" + slot;
        return http.send("PUT", path, body).thenApply(response -> {
            if (response.statusCode() == CONFLICT) {
                return response.body().contains("already_equipped")
                        ? EquipResult.DUPLICATE_SKILL : EquipResult.SLOT_OCCUPIED;
            }
            requireSuccess("PUT", path, response);
            return EquipResult.EQUIPPED;
        });
    }

    /** Fails on a refused request, unlike the client's own read, which only logs it. */
    private static void requireSuccess(String method, String path, HttpResponse<String> response) {
        if (response.statusCode() / 100 != 2) {
            throw new IllegalStateException(method + " " + path + " answered HTTP " + response.statusCode());
        }
    }

    @Override
    public void shutdown() {
        http.close();
    }

    private static String slots(UUID playerUuid) {
        return "/v1/identities/" + playerUuid + "/skills";
    }
}
