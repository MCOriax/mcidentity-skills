package io.github.mcoriax.mcidentityskills.bukkit.util;

import io.github.mcoriax.mcidentityskills.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
import io.github.mcoriax.mcidentityskills.bukkit.gui.SkillGuiLayout;
import org.bukkit.entity.Player;

import static io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages.CHAT;

/**
 * Tells a player how an equip ended.
 *
 * <p>Shared by the menu click and {@code /skill equip}, so both surfaces answer
 * every outcome the same way. Only the duplicate-skill refusal is worded per
 * surface, which is why the caller passes it.</p>
 */
public final class EquipResultMessages {

    private EquipResultMessages() {
    }

    /**
     * Tells the player the outcome.
     *
     * @param player           The player who equipped.
     * @param slot             The skill slot number.
     * @param result           The outcome.
     * @param duplicateMessage The refusal shown for {@link EquipResult#DUPLICATE_SKILL}.
     * @return True when the skill was equipped.
     */
    public static boolean send(Player player, int slot, EquipResult result, String duplicateMessage) {
        switch (result) {
            case EQUIPPED -> {
                CHAT.info(player, "Skill equipped into slot " + slot
                        + ". Equipped skills are permanent.");
                return true;
            }
            case SLOT_OCCUPIED -> CHAT.error(player, "Slot " + slot
                    + " already holds a skill, and equipped skills cannot be removed.");
            case DUPLICATE_SKILL -> CHAT.error(player, duplicateMessage);
            case INVALID_SLOT -> CHAT.error(player,
                    "Slot must be between 1 and " + SkillGuiLayout.slotCount() + ".");
            case NO_PROFESSION -> CHAT.error(player,
                    "You must be wearing a profession to equip a skill.");
            case BASE_PROFESSION -> CHAT.error(player,
                    "Your base " + ActiveProfession.BASE_PROFESSION
                            + " profession cannot equip skills. Wear another profession first.");
            case UNREADABLE_ITEM -> CHAT.error(player, "That item could not be stored.");
            case ITEM_MOVED -> CHAT.error(player,
                    "Keep the skill item in your main hand until it is equipped.");
            case BUSY -> CHAT.error(player, "Your last skill is still being equipped. Try again in a moment.");
            case STORAGE_FAILED -> CHAT.error(player,
                    "The skill could not be equipped right now. You keep the item.");
            case STORAGE_UNCLEAR -> CHAT.error(player, "The storage did not answer. Open /skill later:"
                    + " if the skill is not in the slot, an administrator can restore it from the server log.");
            case PLAYER_OFFLINE -> CHAT.error(player, "That player is not online.");
            case WRONG_PROFESSION -> { }
        }
        return false;
    }
}
