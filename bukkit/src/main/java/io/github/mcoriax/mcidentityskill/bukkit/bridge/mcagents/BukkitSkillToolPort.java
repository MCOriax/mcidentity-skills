package io.github.mcoriax.mcidentityskill.bukkit.bridge.mcagents;

import io.github.mcoriax.mcidentityskill.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityskill.api.model.SkillData;
import io.github.mcoriax.mcidentityskill.bukkit.AbstractMCIdentitySkillPlugin;
import io.github.mcoriax.mcidentityskill.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskill.bukkit.SkillEquipService;
import io.github.mcoriax.mcidentityskill.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityskill.bukkit.util.ItemStackSerializer;
import io.github.mcoriax.mcidentityskill.tools.SkillToolPort;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implements the skill tools' port against the running plugin.
 *
 * <p>The identity lookup is a RAM read from MCIdentity's session cache and the
 * slot read goes through the asynchronous storage facade, so neither blocks a
 * game thread. Decoding a stored item touches the server's item factory, so it
 * hops to the thread that owns the player, exactly as the equip rules do.</p>
 *
 * <p>Every failure — the plugin disabled, storage not wired, the player gone,
 * the read failing — reports {@link State#UNAVAILABLE} rather than an empty
 * loadout, so the AI never tells a player they have no skills when the truth is
 * that they could not be read.</p>
 */
public final class BukkitSkillToolPort implements SkillToolPort {

    private static final Logger LOGGER = Logger.getLogger(BukkitSkillToolPort.class.getName());

    private final AbstractMCIdentitySkillPlugin plugin;

    /**
     * @param plugin The enabled plugin whose services the tools read.
     */
    public BukkitSkillToolPort(AbstractMCIdentitySkillPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }

    @Override
    public boolean isOnlinePlayer(UUID playerUuid) {
        Player player = playerUuid == null ? null : Bukkit.getPlayer(playerUuid);
        return player != null && player.isOnline();
    }

    @Override
    public CompletableFuture<Loadout> loadout(UUID playerUuid) {
        int slots = SkillGuiLayout.slotCount();
        SkillEquipService equipService = plugin.getEquipService();
        MCIdentitySkillService skillService = plugin.getSkillService();
        Player player = playerUuid == null ? null : Bukkit.getPlayer(playerUuid);
        if (!plugin.isEnabled() || equipService == null || skillService == null
                || player == null || Schedulers.get() == null) {
            return CompletableFuture.completedFuture(Loadout.empty(State.UNAVAILABLE, null, slots));
        }

        ActiveIdentity identity = equipService.activeIdentity(player).orElse(null);
        if (identity == null) {
            return CompletableFuture.completedFuture(Loadout.empty(State.NO_IDENTITY, null, slots));
        }
        if (identity.isBaseProfession()) {
            return CompletableFuture.completedFuture(
                    Loadout.empty(State.BASE_PROFESSION, identity.professionCode(), slots));
        }

        return equipService.equipped(identity.identityUuid())
                .thenCompose(equipped -> decodeOnOwner(player, skillService, identity, equipped))
                .exceptionally(error -> {
                    LOGGER.log(Level.WARNING, "Equipped skills could not be read for an AI tool", error);
                    return Loadout.empty(State.UNAVAILABLE, identity.professionCode(), slots);
                });
    }

    /**
     * Decodes the stored slot items on the thread that owns the player.
     *
     * @param player       The player.
     * @param skillService Supplies the codec and the cooldown guard.
     * @param identity     The identity the slots belong to.
     * @param equipped     Slot number to Base64 skill item.
     * @return A future completing with the loadout.
     */
    private CompletableFuture<Loadout> decodeOnOwner(Player player, MCIdentitySkillService skillService,
                                                     ActiveIdentity identity, Map<Integer, String> equipped) {
        int slots = SkillGuiLayout.slotCount();
        if (equipped == null || equipped.isEmpty()) {
            return CompletableFuture.completedFuture(
                    new Loadout(State.READY, identity.professionCode(), slots, List.of()));
        }
        CompletableFuture<Loadout> answer = new CompletableFuture<>();
        Schedulers.runForEntity(player, () -> {
            try {
                List<EquippedSkill> skills = new ArrayList<>();
                for (Map.Entry<Integer, String> entry : new TreeMap<>(equipped).entrySet()) {
                    skills.add(describe(player.getUniqueId(), skillService, entry.getKey(), entry.getValue()));
                }
                answer.complete(new Loadout(State.READY, identity.professionCode(), slots, skills));
            } catch (RuntimeException e) {
                answer.completeExceptionally(e);
            }
        }, () -> answer.complete(Loadout.empty(State.UNAVAILABLE, identity.professionCode(), slots)));
        return answer;
    }

    /**
     * Describes one stored slot item.
     *
     * @param playerUuid   The player, whose cooldowns are read.
     * @param skillService Supplies the codec and the cooldown guard.
     * @param slot         The skill slot number.
     * @param payload      The Base64 item.
     * @return The slot description; unreadable fields are null.
     */
    private static EquippedSkill describe(UUID playerUuid, MCIdentitySkillService skillService,
                                          int slot, String payload) {
        String label = SkillGuiLayout.isValidSlot(slot) ? SkillGuiLayout.label(slot) : "Slot " + slot;
        SkillData skill = null;
        try {
            ItemStack item = ItemStackSerializer.deserialize(payload);
            skill = skillService.codec().read(item).orElse(null);
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            LOGGER.log(Level.FINE, "Equipped skill in slot " + slot + " could not be decoded", e);
        }
        if (skill == null) {
            return new EquippedSkill(slot, label, null, null, null, 0, 0L);
        }
        long remaining = skillService.cooldowns().remainingMillis(playerUuid, skill.skillCode());
        return new EquippedSkill(slot, label, skill.skillCode(), skill.displayName(), skill.profession(),
                skill.cooldownSeconds(), remaining);
    }
}
