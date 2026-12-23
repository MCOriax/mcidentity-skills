package io.github.mcoriax.mcidentityskill.bukkit;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskill.api.ProfessionSource;
import io.github.mcoriax.mcidentityskill.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskill.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityskill.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskill.bukkit.util.ItemStackSerializer;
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
     * The equipped-skill storage.
     */
    private final IMCIdentitySkillDB storage;

    /**
     * Reads and compares the skill codes items carry, which is where they live.
     */
    private final EquippedSkillCodes skillCodes;

    /**
     * @param professionSource Resolves the player's worn profession.
     * @param storage          The equipped-skill storage.
     * @param codec            Reads the skill data stored on an item.
     * @param scheduler        Reaches the thread that owns a player.
     */
    public SkillEquipService(ProfessionSource professionSource, IMCIdentitySkillDB storage,
                             SkillItemCodec codec, PlatformScheduler scheduler) {
        this.professionSource = Objects.requireNonNull(professionSource, "professionSource");
        this.storage = Objects.requireNonNull(storage, "storage");
        this.skillCodes = new EquippedSkillCodes(Objects.requireNonNull(codec, "codec"),
                Objects.requireNonNull(scheduler, "scheduler"));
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
     * Reads the skills a player has equipped.
     *
     * @param playerUuid The player's UUID.
     * @return A future containing slot number to Base64 skill item.
     */
    public CompletableFuture<Map<Integer, String>> equipped(UUID playerUuid) {
        return storage.getEquippedSkills(playerUuid);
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
        return storage.getEquippedSkills(playerUuid).thenCompose(equipped -> {
            if (equipped.containsKey(slot)) {
                return CompletableFuture.completedFuture(EquipResult.SLOT_OCCUPIED);
            }
            return skillCodes.held(player, equipped, incomingCode).thenCompose(held -> {
                if (held) {
                    return CompletableFuture.completedFuture(EquipResult.DUPLICATE_SKILL);
                }
                return storage.setEquippedSkill(playerUuid, slot, payload)
                        .thenApply(ignored -> EquipResult.EQUIPPED);
            });
        });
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
