package io.github.mcoriax.mcidentityskill.bukkit;

import io.github.mcoriax.mcidentityskill.api.ProfessionSource;
import io.github.mcoriax.mcidentityskill.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityskill.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemCodec;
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
 * <p>Two rules dominate, and both live here rather than in the menu so a future
 * command or API caller inherits them without having to remember them:</p>
 *
 * <ul>
 *   <li><strong>An equipped skill is permanent.</strong> A player may fill an
 *       empty slot but may never empty or replace a filled one.</li>
 *   <li><strong>A skill is held once.</strong> A player may not carry the
 *       same skill code in two slots, so the slots hold a set of distinct
 *       skills rather than somewhere to stack one skill for effect.</li>
 * </ul>
 *
 * <p>Every read and write is keyed by the player's own UUID; the worn
 * profession is read once, when the action starts.</p>
 */
public final class SkillEquipService {

    /**
     * Logger for item encoding failures.
     */
    private static final Logger LOGGER = Logger.getLogger(SkillEquipService.class.getName());

    /**
     * Resolves the profession a player is wearing.
     */
    private final ProfessionSource professionSource;

    /**
     * The storage facade.
     */
    private final MCIdentitySkillStorageProvider provider;

    /**
     * Reads and compares the skill codes items carry, which is where they live.
     */
    private final EquippedSkillCodes skillCodes;

    /**
     * @param professionSource Resolves the player's worn profession.
     * @param provider         The storage facade.
     * @param codec            Reads the skill data stored on an item.
     */
    public SkillEquipService(ProfessionSource professionSource, MCIdentitySkillStorageProvider provider,
                             SkillItemCodec codec) {
        this.professionSource = Objects.requireNonNull(professionSource, "professionSource");
        this.provider = Objects.requireNonNull(provider, "provider");
        this.skillCodes = new EquippedSkillCodes(Objects.requireNonNull(codec, "codec"));
    }

    /**
     * The profession a player is currently wearing.
     *
     * @param player The player.
     * @return The worn profession, keyed by the player's UUID, or empty when
     *         MCIdentity reports none.
     */
    public Optional<ActiveProfession> activeProfession(Player player) {
        if (player == null) {
            return Optional.empty();
        }
        UUID playerUuid = player.getUniqueId();
        return professionSource.activeProfession(playerUuid)
                .map(code -> new ActiveProfession(playerUuid, code));
    }

    /**
     * @return The storage facade.
     */
    public MCIdentitySkillStorageProvider provider() {
        return provider;
    }

    /**
     * Reads the skills a player has equipped.
     *
     * @param playerUuid The player's UUID.
     * @return A future containing slot number to Base64 skill item.
     */
    public CompletableFuture<Map<Integer, String>> equipped(UUID playerUuid) {
        return provider.getEquippedSkills(playerUuid);
    }

    /**
     * Equips a skill item into an empty slot of the player a player is wearing.
     *
     * <p>Refuses when the slot number is out of range, when the player wears no
     * worn, when that identity wears the base profession, when the slot is
     * <strong>already occupied</strong>, or when the player <strong>already
     * holds this skill</strong> in another slot. The last two are the rules that
     * make an equipped skill permanent and held once.</p>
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
        ActiveProfession worn = activeProfession(player).orElse(null);
        if (worn == null) {
            return CompletableFuture.completedFuture(EquipResult.NO_PROFESSION);
        }
        // Checked here rather than at the command, so every future caller
        // inherits it the way the rules below are inherited.
        if (worn.isBaseProfession()) {
            return CompletableFuture.completedFuture(EquipResult.BASE_PROFESSION);
        }
        // Read before anything is stored: an item whose skill code cannot be
        // read cannot be compared against the filled slots either, and a
        // restriction that cannot be proved denies.
        String incomingCode = skillCodes.codeOf(skillItem);
        if (incomingCode == null) {
            return CompletableFuture.completedFuture(EquipResult.UNREADABLE_ITEM);
        }
        String payload;
        try {
            payload = ItemStackSerializer.serialize(skillItem);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Skill item could not be serialised", e);
            return CompletableFuture.completedFuture(EquipResult.UNREADABLE_ITEM);
        }

        UUID playerUuid = worn.playerUuid();
        return provider.getEquippedSkills(playerUuid).thenCompose(equipped -> {
            if (equipped.containsKey(slot)) {
                return CompletableFuture.completedFuture(EquipResult.SLOT_OCCUPIED);
            }
            return skillCodes.held(player, equipped, incomingCode).thenCompose(held -> {
                if (held) {
                    return CompletableFuture.completedFuture(EquipResult.DUPLICATE_SKILL);
                }
                return provider.setEquippedSkill(playerUuid, slot, payload)
                        .thenApply(ignored -> EquipResult.EQUIPPED);
            });
        });
    }

    /**
     * Whether a stored item carries the skill code being equipped.
     *
     * @param stored    An item already in a slot; may be null.
     * @param skillCode The normalised code being equipped.
     * @return True when the stored item is the same skill.
     * @see EquippedSkillCodes#matches(ItemStack, String)
     */
    boolean matchesSkillCode(ItemStack stored, String skillCode) {
        return skillCodes.matches(stored, skillCode);
    }

    /**
     * Clears a slot on an administrator's behalf.
     *
     * <p>Separate from {@link #equip} because players have no path to it: it
     * exists so a server owner can correct a bad row, not so a skill can be
     * taken off.</p>
     *
     * @param playerUuid The player's UUID.
     * @param slot         The skill slot number.
     * @return A future that completes when cleared.
     */
    public CompletableFuture<Void> adminClear(UUID playerUuid, int slot) {
        return provider.setEquippedSkill(playerUuid, slot, null);
    }

    /**
     * The outcome of an equip attempt.
     */
    public enum EquipResult {
        /** The skill was written to the slot. */
        EQUIPPED,
        /** The slot already holds a skill, and equipped skills are permanent. */
        SLOT_OCCUPIED,
        /** The player already holds this skill in another slot. */
        DUPLICATE_SKILL,
        /** The slot number is outside the range the menu stores. */
        INVALID_SLOT,
        /** The player is not wearing a profession to equip against. */
        NO_PROFESSION,
        /** The worn profession wears the base profession, which owns no skills. */
        BASE_PROFESSION,
        /** The item could not be read or serialised for storage. */
        UNREADABLE_ITEM
    }
}
