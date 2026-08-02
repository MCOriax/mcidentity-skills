package io.github.mcoriax.mcidentityskill.bukkit;

import io.github.mcoriax.mcidentityskill.api.IdentitySource;
import io.github.mcoriax.mcidentityskill.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityskill.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskill.bukkit.util.ItemStackSerializer;
import io.github.mcoriax.mcidentityskill.common.MCIdentitySkillStorageProvider;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The rules around equipping a skill, kept apart from both storage and the menu.
 *
 * <p>One rule dominates: <strong>an equipped skill is permanent</strong>. A
 * player may fill an empty slot but may never empty a filled one, so the
 * occupancy check lives here rather than in the menu — a future command or API
 * caller gets the same guarantee without having to remember it.</p>
 *
 * <p>Every read and write is keyed by the identity resolved when the action
 * started, so a player who swaps identity mid-interaction cannot write to the
 * identity they just left.</p>
 */
public final class SkillEquipService {

    /**
     * Logger for item encoding failures.
     */
    private static final Logger LOGGER = Logger.getLogger(SkillEquipService.class.getName());

    /**
     * Resolves the identity a player is wearing.
     */
    private final IdentitySource identitySource;

    /**
     * The storage facade.
     */
    private final MCIdentitySkillStorageProvider provider;

    /**
     * @param identitySource Resolves the player's active identity.
     * @param provider       The storage facade.
     */
    public SkillEquipService(IdentitySource identitySource, MCIdentitySkillStorageProvider provider) {
        this.identitySource = Objects.requireNonNull(identitySource, "identitySource");
        this.provider = Objects.requireNonNull(provider, "provider");
    }

    /**
     * The identity a player is currently wearing.
     *
     * @param player The player.
     * @return The active identity, or empty when they wear none.
     */
    public Optional<ActiveIdentity> activeIdentity(Player player) {
        return player == null ? Optional.empty() : identitySource.activeIdentity(player.getUniqueId());
    }

    /**
     * @return The storage facade.
     */
    public MCIdentitySkillStorageProvider provider() {
        return provider;
    }

    /**
     * Reads the skills an identity has equipped.
     *
     * @param identityUuid The identity UUID.
     * @return A future containing slot number to Base64 skill item.
     */
    public CompletableFuture<Map<Integer, String>> equipped(UUID identityUuid) {
        return provider.getEquippedSkills(identityUuid);
    }

    /**
     * Equips a skill item into an empty slot of the identity a player is wearing.
     *
     * <p>Refuses when the slot number is out of range, when the player wears no
     * identity, when that identity plays the base profession, or when the slot
     * is <strong>already occupied</strong> — the last being the rule that makes
     * an equipped skill permanent.</p>
     *
     * @param player    The player performing the change.
     * @param slot      The skill slot number.
     * @param skillItem The skill item to equip.
     * @return A future completing with the outcome.
     */
    public CompletableFuture<EquipResult> equip(Player player, int slot, ItemStack skillItem) {
        if (!SkillGuiLayout.isValidSlot(slot)) {
            return CompletableFuture.completedFuture(EquipResult.INVALID_SLOT);
        }
        ActiveIdentity identity = activeIdentity(player).orElse(null);
        if (identity == null) {
            return CompletableFuture.completedFuture(EquipResult.NO_IDENTITY);
        }
        // Checked here rather than at the command, so every future caller
        // inherits it the way the permanence rule below is inherited.
        if (identity.isBaseProfession()) {
            return CompletableFuture.completedFuture(EquipResult.BASE_PROFESSION);
        }
        String payload;
        try {
            payload = ItemStackSerializer.serialize(skillItem);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Skill item could not be serialised", e);
            return CompletableFuture.completedFuture(EquipResult.UNREADABLE_ITEM);
        }

        UUID identityUuid = identity.identityUuid();
        return provider.getEquippedSkills(identityUuid).thenCompose(equipped -> {
            if (equipped.containsKey(slot)) {
                return CompletableFuture.completedFuture(EquipResult.SLOT_OCCUPIED);
            }
            return provider.setEquippedSkill(identityUuid, slot, payload)
                    .thenApply(ignored -> EquipResult.EQUIPPED);
        });
    }

    /**
     * Clears a slot on an administrator's behalf.
     *
     * <p>Separate from {@link #equip} because players have no path to it: it
     * exists so a server owner can correct a bad row, not so a skill can be
     * taken off.</p>
     *
     * @param identityUuid The identity UUID.
     * @param slot         The skill slot number.
     * @return A future that completes when cleared.
     */
    public CompletableFuture<Void> adminClear(UUID identityUuid, int slot) {
        return provider.setEquippedSkill(identityUuid, slot, null);
    }

    /**
     * The outcome of an equip attempt.
     */
    public enum EquipResult {
        /** The skill was written to the slot. */
        EQUIPPED,
        /** The slot already holds a skill, and equipped skills are permanent. */
        SLOT_OCCUPIED,
        /** The slot number is outside the range the menu stores. */
        INVALID_SLOT,
        /** The player is not wearing an identity to equip against. */
        NO_IDENTITY,
        /** The worn identity plays the base profession, which owns no skills. */
        BASE_PROFESSION,
        /** The item could not be serialised for storage. */
        UNREADABLE_ITEM
    }
}
