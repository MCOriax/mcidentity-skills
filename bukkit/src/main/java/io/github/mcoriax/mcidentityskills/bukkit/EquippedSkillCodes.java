package io.github.mcoriax.mcidentityskills.bukkit;

import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import io.github.mcoriax.mcidentityskills.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskills.bukkit.util.ItemStackSerializer;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reads the skill code an item carries and compares it against the items a
 * player already holds in their slots.
 *
 * <p>Split from {@link SkillEquipService} so the service holds the equip rules
 * and this class holds the one question they ask of items: is this the same
 * skill as one already equipped.</p>
 */
final class EquippedSkillCodes {

    /**
     * Logger for slot decoding failures.
     */
    private static final Logger LOGGER = Logger.getLogger(SkillEquipService.class.getName());

    /**
     * Reads the skill data stored on an item.
     */
    private final SkillItemCodec codec;

    /**
     * @param codec Reads the skill data stored on an item.
     */
    EquippedSkillCodes(SkillItemCodec codec) {
        this.codec = codec;
    }

    /**
     * Whether one of the slots already holds a skill code.
     *
     * <p>The slots hold whole items, so answering this means decoding them and
     * reading each one's code — the item is where a skill's code lives, and
     * nothing else records it. Decoding touches the server's item factory, so call
     * it on the thread that owns the player.</p>
     *
     * <p>An entry that cannot be decoded counts as a match. It cannot be compared,
     * and allowing the equip would assert the slots differ without having
     * checked.</p>
     *
     * @param equipped  Slot number to Base64 skill item.
     * @param skillCode The code being equipped, already normalised.
     * @return True when the skill is already held.
     */
    boolean held(Map<Integer, String> equipped, String skillCode) {
        for (Map.Entry<Integer, String> entry : equipped.entrySet()) {
            try {
                if (matches(ItemStackSerializer.deserialize(entry.getValue()), skillCode)) {
                    return true;
                }
            } catch (IOException | ClassNotFoundException | RuntimeException e) {
                LOGGER.log(Level.WARNING, "Equipped skill in slot " + entry.getKey()
                        + " could not be decoded; refusing the equip", e);
                return true;
            }
        }
        return false;
    }

    /**
     * Whether a stored item carries the skill code being equipped.
     *
     * @param stored    An item already in a slot; may be null.
     * @param skillCode The normalised code being equipped.
     * @return True when the stored item is the same skill.
     */
    boolean matches(ItemStack stored, String skillCode) {
        return skillCode.equals(codeOf(stored));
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
    String codeOf(ItemStack item) {
        return codec.read(item).map(EquippedSkillCodes::codeOf).orElse(null);
    }

    /**
     * The normalised code of a skill.
     *
     * @param skill The skill.
     * @return The lower-cased skill code.
     */
    static String codeOf(SkillData skill) {
        return skill.skillCode().trim().toLowerCase(Locale.ROOT);
    }
}
