package io.github.mcoriax.mcidentityskills.common;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcoriax.mcidentityskills.api.IdentitySkill;
import io.github.mcoriax.mcidentityskills.api.SkillAccessPolicy;
import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
import io.github.mcoriax.mcidentityskills.api.model.SkillAccessResult;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The whole API of MCIdentitySkills. Get it from Bukkit's services manager under
 * this class.
 *
 * <p>Unless a function says otherwise it may be called on any thread and does not
 * block. A future may complete on a storage thread or a server thread, so go back
 * to the player's thread before you use the server API.</p>
 */
public final class MCIdentitySkillsProvider {

    private final EquippedSkillReader equipped;
    private final SkillServer server;
    private final SkillAccessPolicy policy;
    private final SkillHandlers handlers;
    private final SkillCooldowns cooldowns;
    private final AgentAccess agents;

    /**
     * Creates the provider. Only MCIdentitySkills does this.
     *
     * @param storage   the storage of equipped skills
     * @param server    the running server
     * @param policy    the profession restriction
     * @param handlers  the custom skills
     * @param cooldowns the running cooldowns
     * @param agents    the {@code agents} block of config.yml
     */
    public MCIdentitySkillsProvider(IMCIdentitySkillDB storage, SkillServer server, SkillAccessPolicy policy,
                                    SkillHandlers handlers, SkillCooldowns cooldowns, AgentAccess agents) {
        this.equipped = new EquippedSkillReader(storage, server);
        this.server = Objects.requireNonNull(server, "server");
        this.policy = Objects.requireNonNull(policy, "policy");
        this.handlers = Objects.requireNonNull(handlers, "handlers");
        this.cooldowns = Objects.requireNonNull(cooldowns, "cooldowns");
        this.agents = Objects.requireNonNull(agents, "agents");
    }

    /**
     * Registers a custom skill. A skill item whose skill code equals its id runs
     * it instead of a MythicMobs skill. Unregister it in your {@code onDisable}.
     *
     * @param skill the skill
     * @return true when registered; false when the id is taken, and the first one is kept
     * @throws NullPointerException     when the skill is null
     * @throws IllegalArgumentException when the id is null or blank
     */
    public boolean registerSkill(IdentitySkill skill) {
        return handlers.register(Objects.requireNonNull(skill, "skill"));
    }

    /**
     * Removes a custom skill. Items with its code go to MythicMobs again.
     *
     * @param id the id; letter case is ignored
     * @return true when a custom skill was removed
     */
    public boolean unregisterSkill(String id) {
        return handlers.unregister(id);
    }

    /**
     * Reports whether a custom skill is registered. MythicMobs skills are not counted.
     *
     * @param id the id; letter case is ignored
     * @return true when it is
     */
    public boolean hasSkill(String id) {
        return handlers.has(id);
    }

    /**
     * Checks the profession restriction for one player and skill, from RAM.
     * Cooldown and slots are not part of it.
     *
     * @param playerUuid the player
     * @param skill      what the item defines; null counts as a malformed item
     * @return the outcome; anything that cannot be proven is denied
     */
    public SkillAccessResult checkSkill(UUID playerUuid, SkillData skill) {
        return policy.evaluate(playerUuid, skill);
    }

    /**
     * Reads the items in a player's skill slots, online or not.
     *
     * @param playerUuid the player
     * @return a future with slot number to the stored item as Base64; fails when storage fails
     */
    public CompletableFuture<Map<Integer, String>> getEquippedItems(UUID playerUuid) {
        return equipped.items(playerUuid);
    }

    /**
     * Reads the skills in a player's slots, online or not.
     *
     * @param playerUuid the player
     * @return a future with slot number to skill data. A slot in the map is taken;
     *         it holds empty when its item cannot be read. Fails when storage fails
     */
    public CompletableFuture<Map<Integer, Optional<SkillData>>> getEquippedSkills(UUID playerUuid) {
        return equipped.skills(playerUuid);
    }

    /**
     * Equips the skill item in an online player's main hand into a slot, for good.
     * The same rules as the skill menu apply: the worn profession matches, the slot
     * is free and the skill is in no other slot. One item is taken from the hand.
     * No permission is checked. A player whose profession does not match is told so.
     *
     * @param playerUuid the player
     * @param slot       the slot, 1 to 10
     * @return a future with the outcome; {@code EQUIPPED} is the only success
     */
    public CompletableFuture<EquipResult> equipHeldSkill(UUID playerUuid, int slot) {
        return server.equipHeld(playerUuid, slot);
    }

    /**
     * Creates a skill item and gives it to an online player. What does not fit in
     * the inventory drops at their feet. No permission is checked.
     *
     * @param playerUuid the player
     * @param skill      what the item defines
     * @return a future with true when given; false when the player is offline or the
     *         item could not be written
     */
    public CompletableFuture<Boolean> giveSkillItem(UUID playerUuid, SkillData skill) {
        return server.give(playerUuid, skill);
    }

    /**
     * Reads how long a player must wait before an item's own cooldown ends.
     * MythicMobs' cooldowns are not included.
     *
     * @param playerUuid the player
     * @param skillCode  the skill code, not null
     * @return milliseconds left, or 0 when ready
     */
    public long getSkillCooldownMillis(UUID playerUuid, String skillCode) {
        return cooldowns.remainingMillis(playerUuid, skillCode);
    }

    /**
     * Gets the {@code agents} block of config.yml as it is written.
     *
     * @return The settings; {@code global} values are not resolved.
     */
    public AgentsSettings getAgentsSettings() {
        return agents.settings();
    }

    /**
     * Gets the model the agent work of this plugin runs on: {@code agents.text}, or the one of
     * MCAgents when it is {@code global}.
     *
     * @return The model, blank when it is global and MCAgents has none.
     */
    public String getAgentsModel() {
        return agents.model(Modality.TEXT);
    }

    /**
     * Gets the OpenRouter API key the agent work of this plugin spends: {@code agents.token}, or the
     * one of MCAgents when it is {@code global}. Never log or show it.
     *
     * @return The key, blank when it is global and MCAgents has none.
     */
    public String getAgentsToken() {
        return agents.token();
    }
}
