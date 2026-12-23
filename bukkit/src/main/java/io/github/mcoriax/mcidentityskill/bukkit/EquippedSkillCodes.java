package io.github.mcoriax.mcidentityskill.bukkit;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskill.api.model.SkillData;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskill.bukkit.util.ItemStackSerializer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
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
     * Reaches the thread that owns a player.
     */
    private final PlatformScheduler scheduler;

    /**
     * @param codec     Reads the skill data stored on an item.
     * @param scheduler Reaches the thread that owns a player.
     */
    EquippedSkillCodes(SkillItemCodec codec, PlatformScheduler scheduler) {
        this.codec = codec;
        this.scheduler = scheduler;
    }

    /**
     * Whether a player already holds a skill code in one of its slots.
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
    CompletableFuture<Boolean> held(Player player, Map<Integer, String> equipped,
                                                  String skillCode) {
        if (equipped.isEmpty()) {
            return CompletableFuture.completedFuture(false);
        }

        CompletableFuture<Boolean> answer = new CompletableFuture<>();
        scheduler.runForEntity(player, () -> {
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
                if (matches(stored, skillCode)) {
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
        return codec.read(item)
                .map(SkillData::skillCode)
                .map(code -> code.trim().toLowerCase(Locale.ROOT))
                .orElse(null);
    }
}
