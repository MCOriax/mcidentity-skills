package io.github.mcoriax.mcidentityskills.common;

import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Reads the equipped slots, as stored items or as skill data.
 */
final class EquippedSkillReader {

    private final IMCIdentitySkillDB storage;
    private final SkillServer server;

    EquippedSkillReader(IMCIdentitySkillDB storage, SkillServer server) {
        this.storage = Objects.requireNonNull(storage, "storage");
        this.server = Objects.requireNonNull(server, "server");
    }

    CompletableFuture<Map<Integer, String>> items(UUID playerUuid) {
        return storage.getEquippedSkills(playerUuid);
    }

    CompletableFuture<Map<Integer, Optional<SkillData>>> skills(UUID playerUuid) {
        return items(playerUuid).thenCompose(items -> server.decode(playerUuid, items));
    }
}
