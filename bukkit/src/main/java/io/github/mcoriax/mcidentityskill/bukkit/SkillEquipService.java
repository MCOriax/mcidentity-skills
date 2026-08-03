package io.github.mcoriax.mcidentityskill.bukkit;

import io.github.mcoriax.mcidentityskill.api.IdentitySource;
import io.github.mcoriax.mcidentityskill.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityskill.api.model.SkillData;
import io.github.mcoriax.mcidentityskill.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityskill.bukkit.util.ItemStackSerializer;
import io.github.mcoriax.mcidentityskill.common.MCIdentitySkillStorageProvider;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.Locale;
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
 *   <li><strong>A skill is held once.</strong> An identity may not carry the
 *       same skill code in two slots, so the slots hold a set of distinct
 *       skills rather than somewhere to stack one skill for effect.</li>
 * </ul>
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
     * Reads the skill code off an item, which is where it lives.
     */
    private final SkillItemCodec codec;

    /**
     * @param identitySource Resolves the player's active identity.
     * @param provider       The storage facade.
     * @param codec          Reads the skill data stored on an item.
     */
    public SkillEquipService(IdentitySource identitySource, MCIdentitySkillStorageProvider provider,
                             SkillItemCodec codec) {
        this.identitySource = Objects.requireNonNull(identitySource, "identitySource");
        this.provider = Objects.requireNonNull(provider, "provider");
        this.codec = Objects.requireNonNull(codec, "codec");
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
     * identity, when that identity plays the base profession, when the slot is
     * <strong>already occupied</strong>, or when the identity <strong>already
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
        ActiveIdentity identity = activeIdentity(player).orElse(null);
        if (identity == null) {
            return CompletableFuture.completedFuture(EquipResult.NO_IDENTITY);
        }
        // Checked here rather than at the command, so every future caller
        // inherits it the way the rules below are inherited.
        if (identity.isBaseProfession()) {
            return CompletableFuture.completedFuture(EquipResult.BASE_PROFESSION);
        }
        // Read before anything is stored: an item whose skill code cannot be
        // read cannot be compared against the filled slots either, and a
        // restriction that cannot be proved denies.
        String incomingCode = skillCodeOf(skillItem);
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

        UUID identityUuid = identity.identityUuid();
        return provider.getEquippedSkills(identityUuid).thenCompose(equipped -> {
            if (equipped.containsKey(slot)) {
                return CompletableFuture.completedFuture(EquipResult.SLOT_OCCUPIED);
            }
            return holdsSkill(player, equipped, incomingCode).thenCompose(held -> {
                if (held) {
                    return CompletableFuture.completedFuture(EquipResult.DUPLICATE_SKILL);
                }
                return provider.setEquippedSkill(identityUuid, slot, payload)
                        .thenApply(ignored -> EquipResult.EQUIPPED);
            });
        });
    }

    /**
     * Whether an identity already holds a skill code in one of its slots.
     *
     * <p>The slots hold whole items, so answering this means decoding them and
     * reading each one's code — the item is where a skill's code lives, and
     * nothing else records it. Decoding touches the server's item factory, so it
     * happens on the thread that owns the player rather than on the storage
     * thread the read completed on.</p>
     *
     * <p>An entry that cannot be decoded, and a player whose thread has retired,
     * both count as a match. Neither can be compared, and allowing the equip
     * would assert the slots differ without having checked.</p>
     *
     * @param player    The player whose thread owns the decode.
     * @param equipped  Slot number to Base64 skill item.
     * @param skillCode The code being equipped, already normalised.
     * @return A future completing with true when the skill is already held.
     */
    private CompletableFuture<Boolean> holdsSkill(Player player, Map<Integer, String> equipped,
                                                  String skillCode) {
        if (equipped.isEmpty()) {
            return CompletableFuture.completedFuture(false);
        }

        CompletableFuture<Boolean> answer = new CompletableFuture<>();
        Schedulers.runForEntity(player, () -> {
            for (Map.Entry<Integer, String> entry : equipped.entrySet()) {
                ItemStack stored;
                try {
                    stored = ItemStackSerializer.deserialize(entry.getValue());
                } catch (IOException | ClassNotFoundException | RuntimeException e) {
                    LOGGER.log(Level.WARNING, "Equipped skill in slot " + entry.getKey()
                            + " could not be decoded; refusing the equip", e);
                    answer.complete(true);
                    return;
                }
                if (matchesSkillCode(stored, skillCode)) {
                    answer.complete(true);
                    return;
                }
            }
            answer.complete(false);
        }, () -> answer.complete(true));
        return answer;
    }

    /**
     * Whether a stored item carries the skill code being equipped.
     *
     * <p>Package-private so the comparison can be exercised on its own: the
     * decoding around it needs a running server, but the rule it implements —
     * two spellings of one code are one skill — does not.</p>
     *
     * @param stored    An item already in a slot; may be null.
     * @param skillCode The normalised code being equipped.
     * @return True when the stored item is the same skill.
     */
    boolean matchesSkillCode(ItemStack stored, String skillCode) {
        return skillCode.equals(skillCodeOf(stored));
    }

    /**
     * The normalised skill code an item carries, or null when it carries none.
     *
     * <p>Normalised so two spellings of one skill cannot occupy two slots: a
     * code is a MythicMobs ID typed by hand into a command, and
     * {@code Quarry_Sense} and {@code quarry_sense} name the same skill.</p>
     *
     * @param item The item to read; may be null.
     * @return The lower-cased skill code, or null.
     */
    private String skillCodeOf(ItemStack item) {
        return codec.read(item)
                .map(SkillData::skillCode)
                .map(code -> code.trim().toLowerCase(Locale.ROOT))
                .orElse(null);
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
        /** The identity already holds this skill in another slot. */
        DUPLICATE_SKILL,
        /** The slot number is outside the range the menu stores. */
        INVALID_SLOT,
        /** The player is not wearing an identity to equip against. */
        NO_IDENTITY,
        /** The worn identity plays the base profession, which owns no skills. */
        BASE_PROFESSION,
        /** The item could not be read or serialised for storage. */
        UNREADABLE_ITEM
    }
}
