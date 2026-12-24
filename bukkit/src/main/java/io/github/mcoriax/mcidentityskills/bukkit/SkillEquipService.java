package io.github.mcoriax.mcidentityskills.bukkit;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskills.api.ProfessionSource;
import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskills.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityskills.api.model.SkillAccessResult;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import io.github.mcoriax.mcidentityskills.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskills.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskills.bukkit.util.ItemStackSerializer;
import io.github.mcoriax.mcidentityskills.bukkit.util.PlayerItems;
import io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages;
import io.github.mcoriax.mcidentityskills.common.ProfessionMatcher;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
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

    private final SkillItemCodec codec;
    private final PlatformScheduler scheduler;

    /**
     * The players with an equip that has not finished.
     */
    private final Set<UUID> equipping = ConcurrentHashMap.newKeySet();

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
        this.codec = Objects.requireNonNull(codec, "codec");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.skillCodes = new EquippedSkillCodes(codec);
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
     * @return A future containing slot number to Base64 skill item. It fails when
     *         they could not be read.
     */
    public CompletableFuture<Map<Integer, String>> equipped(UUID playerUuid) {
        return storage.getEquippedSkills(playerUuid);
    }

    /**
     * Equips the skill item in the player's main hand into an empty slot. Must be
     * called on the thread that owns the player.
     *
     * <p>The item leaves the hand before it is stored and comes back when it was
     * not stored, so it exists in one place at every moment.</p>
     *
     * @param player    The player performing the change.
     * @param slot      The skill slot number.
     * @param skillItem The item in the player's main hand.
     * @return A future completing with the outcome. It never fails.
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

        // Read before anything is stored: an item whose skill cannot be read
        // cannot be checked against the rules, and a restriction that cannot be
        // proved denies.
        SkillData skill = codec.read(skillItem).orElse(null);
        if (skill == null) {
            return CompletableFuture.completedFuture(EquipResult.UNREADABLE_ITEM);
        }
        if (!ProfessionMatcher.matches(skill.profession(), worn.professionCode())) {
            SkillMessages.denied(player,
                    SkillAccessResult.professionMismatch(skill.profession(), worn.professionCode()));
            return CompletableFuture.completedFuture(EquipResult.WRONG_PROFESSION);
        }

        ItemStack offered = skillItem.clone();
        offered.setAmount(1);
        String payload;
        try {
            payload = ItemStackSerializer.serialize(offered);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Skill item could not be serialised", e);
            return CompletableFuture.completedFuture(EquipResult.UNREADABLE_ITEM);
        }

        UUID playerUuid = worn.playerUuid();
        // One at a time, because the check for the same skill in another slot
        // only sees what is already stored.
        if (!equipping.add(playerUuid)) {
            return CompletableFuture.completedFuture(EquipResult.BUSY);
        }
        return CompletableFuture.completedFuture(playerUuid)
                .thenCompose(storage::getEquippedSkills)
                .thenCompose(equipped -> equipped.containsKey(slot)
                        ? CompletableFuture.completedFuture(EquipResult.SLOT_OCCUPIED)
                        : takeFromHand(player, equipped, EquippedSkillCodes.codeOf(skill), offered))
                .thenCompose(result -> result == EquipResult.EQUIPPED
                        ? store(player, slot, payload, offered)
                        : CompletableFuture.completedFuture(result))
                .exceptionally(error -> {
                    LOGGER.log(Level.WARNING, "Equipped skills could not be read; nothing was equipped", error);
                    return EquipResult.STORAGE_FAILED;
                })
                .whenComplete((result, error) -> equipping.remove(playerUuid));
    }

    /**
     * Compares the filled slots and takes the item, both on the player's thread.
     *
     * @return A future holding {@link EquipResult#EQUIPPED} when the item was taken
     *         and can be stored, and the refusal otherwise.
     */
    private CompletableFuture<EquipResult> takeFromHand(Player player, Map<Integer, String> equipped,
                                                        String skillCode, ItemStack offered) {
        CompletableFuture<EquipResult> answer = new CompletableFuture<>();
        scheduler.runForEntity(player, () -> {
            try {
                if (skillCodes.held(equipped, skillCode)) {
                    answer.complete(EquipResult.DUPLICATE_SKILL);
                    return;
                }
                // The player may have moved or dropped the item while the slots were read.
                ItemStack held = player.getInventory().getItemInMainHand();
                if (!offered.isSimilar(held)) {
                    answer.complete(EquipResult.ITEM_MOVED);
                    return;
                }
                held.setAmount(held.getAmount() - 1);
            } catch (RuntimeException e) {
                answer.completeExceptionally(e);
                return;
            }
            answer.complete(EquipResult.EQUIPPED);
        }, () -> answer.complete(EquipResult.ITEM_MOVED));
        return answer;
    }

    /**
     * Stores an item already taken from the player, and gives it back when that failed.
     */
    private CompletableFuture<EquipResult> store(Player player, int slot, String payload, ItemStack offered) {
        return CompletableFuture.completedFuture(payload)
                .thenCompose(item -> storage.equipSkill(player.getUniqueId(), slot, item))
                .handle((stored, error) -> {
                    if (error != null) {
                        LOGGER.log(Level.WARNING, "A skill could not be stored; giving the item back", error);
                        return EquipResult.STORAGE_FAILED;
                    }
                    return stored ? EquipResult.EQUIPPED : EquipResult.SLOT_OCCUPIED;
                })
                .thenApply(result -> {
                    if (result != EquipResult.EQUIPPED) {
                        giveBack(player, offered, payload);
                    }
                    return result;
                });
    }

    private void giveBack(Player player, ItemStack offered, String payload) {
        // The payload is the whole item, so an administrator can restore it.
        Runnable gone = () -> LOGGER.severe("A skill item of " + player.getUniqueId()
                + " was not stored, and the player is gone. The item: " + payload);
        try {
            scheduler.runForEntity(player, () -> PlayerItems.give(player, offered), gone);
        } catch (RuntimeException e) {
            // A server that is stopping accepts no more tasks.
            gone.run();
        }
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
        UNREADABLE_ITEM,
        /** The item belongs to another profession. The player has already been told which. */
        WRONG_PROFESSION,
        /** The item left the player's main hand before it could be taken. */
        ITEM_MOVED,
        /** Another equip of this player has not finished. */
        BUSY,
        /** The slots could not be read or written. The player keeps the item. */
        STORAGE_FAILED
    }
}
