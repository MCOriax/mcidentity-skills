package io.github.mcoriax.mcidentityskills.bukkit.bridge.mcagents;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcoriax.mcidentityskills.api.ProfessionSource;
import io.github.mcoriax.mcidentityskills.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import io.github.mcoriax.mcidentityskills.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskills.tools.SkillToolPort;
import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Implements the skill tools' port against the running plugin.
 *
 * <p>The profession is a RAM read and the slots come from the provider, so
 * nothing blocks a game thread.</p>
 *
 * <p>Every failure — the plugin disabled, storage not wired, the player gone,
 * the read failing — reports {@link State#UNAVAILABLE} rather than an empty
 * loadout, so the AI never tells a player they have no skills when the truth is
 * that they could not be read.</p>
 */
public final class BukkitSkillToolPort implements SkillToolPort {

    private static final Logger LOGGER = Logger.getLogger(BukkitSkillToolPort.class.getName());

    private final Plugin plugin;
    private final ProfessionSource professions;
    private final MCIdentitySkillsProvider provider;

    /**
     * Creates the port.
     *
     * @param plugin      The running plugin.
     * @param professions Reads the worn profession.
     * @param provider    Reads the equipped skills and their cooldowns.
     */
    public BukkitSkillToolPort(Plugin plugin, ProfessionSource professions, MCIdentitySkillsProvider provider) {
        this.plugin = plugin;
        this.professions = professions;
        this.provider = provider;
    }

    @Override
    public boolean isOnlinePlayer(UUID playerUuid) {
        Player player = playerUuid == null ? null : Bukkit.getPlayer(playerUuid);
        return player != null && player.isOnline();
    }

    @Override
    public Optional<UUID> findOnline(String nameOrUuid) {
        Player player = Bukkit.getPlayerExact(nameOrUuid);
        if (player == null) {
            try {
                player = Bukkit.getPlayer(UUID.fromString(nameOrUuid));
            } catch (IllegalArgumentException e) {
                return Optional.empty();
            }
        }
        return Optional.ofNullable(player).map(Player::getUniqueId);
    }

    @Override
    public CompletableFuture<Boolean> give(UUID playerUuid, SkillData skill) {
        return provider.giveSkillItem(playerUuid, skill);
    }

    @Override
    public CompletableFuture<EquipResult> equipHeld(UUID playerUuid, int slot) {
        return provider.equipHeldSkill(playerUuid, slot);
    }

    /**
     * Writes the equipped skills of any player for an operator, also of an offline one.
     *
     * @param player The player.
     * @return A future with one line for each filled slot.
     */
    public CompletableFuture<String> describe(UUID player) {
        return provider.getEquippedSkills(player).thenApply(equipped -> equipped.isEmpty() ? "No skill is equipped."
                : new TreeMap<>(equipped).entrySet().stream()
                        .map(entry -> line(describe(player, entry.getKey(), entry.getValue().orElse(null))))
                        .collect(Collectors.joining("\n")));
    }

    private static String line(EquippedSkill skill) {
        if (!skill.readable()) {
            return "- " + skill.slotLabel() + ": an item that could not be read";
        }
        return "- " + skill.slotLabel() + ": " + (skill.displayName() == null ? "" : Messages.plain(skill.displayName()) + ", ")
                + "skill " + skill.skillCode() + ", profession " + skill.profession()
                + (skill.cooldownSeconds() > 0 ? ", cooldown " + skill.cooldownSeconds() + " seconds" : "");
    }

    @Override
    public CompletableFuture<Loadout> loadout(UUID playerUuid) {
        int slots = SkillGuiLayout.slotCount();
        Player player = playerUuid == null ? null : Bukkit.getPlayer(playerUuid);
        if (!plugin.isEnabled() || player == null) {
            return CompletableFuture.completedFuture(Loadout.empty(State.UNAVAILABLE, null, slots));
        }

        ActiveProfession worn = professions.activeProfession(playerUuid)
                .map(code -> new ActiveProfession(playerUuid, code)).orElse(null);
        if (worn == null) {
            return CompletableFuture.completedFuture(Loadout.empty(State.NO_PROFESSION, null, slots));
        }
        if (worn.isBaseProfession()) {
            return CompletableFuture.completedFuture(
                    Loadout.empty(State.BASE_PROFESSION, worn.professionCode(), slots));
        }

        return provider.getEquippedSkills(playerUuid)
                .thenApply(equipped -> new Loadout(State.READY, worn.professionCode(), slots,
                        new TreeMap<>(equipped).entrySet().stream()
                                .map(entry -> describe(playerUuid, entry.getKey(), entry.getValue().orElse(null)))
                                .toList()))
                .exceptionally(error -> {
                    LOGGER.log(Level.WARNING, "Equipped skills could not be read for an AI tool", error);
                    return Loadout.empty(State.UNAVAILABLE, worn.professionCode(), slots);
                });
    }

    private EquippedSkill describe(UUID playerUuid, int slot, SkillData skill) {
        String label = SkillGuiLayout.isValidSlot(slot) ? SkillGuiLayout.label(slot) : "Slot " + slot;
        if (skill == null) {
            return new EquippedSkill(slot, label, null, null, null, 0, 0L);
        }
        return new EquippedSkill(slot, label, skill.skillCode(), skill.displayName(), skill.profession(),
                skill.cooldownSeconds(), provider.getSkillCooldownMillis(playerUuid, skill.skillCode()));
    }
}
