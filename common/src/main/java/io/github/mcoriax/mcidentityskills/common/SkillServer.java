package io.github.mcoriax.mcidentityskills.common;

import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The work of {@link MCIdentitySkillsProvider} that needs the running server.
 * The plugin implements it.
 */
public interface SkillServer {

    /** Equips the skill item in the player's main hand into a slot. */
    CompletableFuture<EquipResult> equipHeld(UUID playerUuid, int slot);

    /** Reads stored skill items. A slot whose item cannot be read holds empty. */
    CompletableFuture<Map<Integer, Optional<SkillData>>> decode(UUID playerUuid, Map<Integer, String> items);

    /** Creates a skill item and gives it to an online player. */
    CompletableFuture<Boolean> give(UUID playerUuid, SkillData skill);
}
