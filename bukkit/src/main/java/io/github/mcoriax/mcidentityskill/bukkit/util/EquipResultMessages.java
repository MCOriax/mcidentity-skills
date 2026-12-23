package io.github.mcoriax.mcidentityskill.bukkit.util;

import io.github.mcoriax.mcidentityskill.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityskill.bukkit.SkillEquipService.EquipResult;
import io.github.mcoriax.mcidentityskill.bukkit.gui.SkillGuiLayout;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import static io.github.mcoriax.mcidentityskill.bukkit.util.SkillMessages.CHAT;

/**
 * Applies an equip outcome on the player's thread: consumes the held item when
 * it was stored, and tells the player what happened.
 *
 * <p>Shared by the menu click and {@code /skill equip}, so both surfaces answer
 * every outcome the same way. Only the duplicate-skill refusal is worded per
 * surface, which is why the caller passes it.</p>
 */
public final class EquipResultMessages {

    private EquipResultMessages() {
    }

    /**
     * Applies the outcome. Must run on the thread that owns the player.
     *
     * @param player           The player who equipped.
     * @param held             The item that was offered for the slot.
     * @param slot             The skill slot number.
     * @param result           The outcome.
     * @param duplicateMessage The refusal shown for {@link EquipResult#DUPLICATE_SKILL}.
     * @return True when the skill was equipped.
     */
    public static boolean apply(Player player, ItemStack held, int slot, EquipResult result,
                                String duplicateMessage) {
        switch (result) {
            case EQUIPPED -> {
                held.setAmount(held.getAmount() - 1);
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
        }
        return false;
    }
}
