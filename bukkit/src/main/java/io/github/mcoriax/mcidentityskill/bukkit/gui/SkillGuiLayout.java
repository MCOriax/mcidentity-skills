package io.github.mcoriax.mcidentityskill.bukkit.gui;

/**
 * The fixed layout of the skill menu: which inventory slot shows which skill slot.
 *
 * <p>Deliberately identical to {@code RuneGuiLayout} in MCIdentityRune — same
 * size, same close button, same ten positions in the same order — so a player
 * who has learned one menu already knows the other.</p>
 *
 * <p>Kept apart from the rendering code so the mapping between an inventory
 * position and a stored slot number is written down exactly once. Getting it
 * wrong in one direction and right in the other would silently equip skills
 * into the wrong slot, so both directions are derived from a single table.</p>
 */
public final class SkillGuiLayout {

    /**
     * The menu size, in inventory slots.
     */
    public static final int SIZE = 54;

    /**
     * The inventory slot holding the close button.
     */
    public static final int CLOSE_SLOT = 45;

    /**
     * The menu title, also used to recognise the menu on click.
     */
    public static final String TITLE = "Skill GUI";

    /**
     * Inventory slots in skill slot order: index 0 is skill slot 1.
     *
     * <p>The last entry is the ultimate slot. This ordering is the stored slot
     * numbering and must not be reordered — existing rows reference it.</p>
     */
    private static final int[] SLOT_ORDER = {10, 12, 14, 16, 29, 31, 33, 48, 50, 53};

    /**
     * The skill slot number reserved for the ultimate skill.
     */
    public static final int ULTIMATE_SLOT = SLOT_ORDER.length;

    private SkillGuiLayout() {
    }

    /**
     * @return The number of skill slots an identity has.
     */
    public static int slotCount() {
        return SLOT_ORDER.length;
    }

    /**
     * Maps a skill slot number to its inventory position.
     *
     * @param skillSlot The skill slot number, starting at 1.
     * @return The inventory slot.
     * @throws IllegalArgumentException If the skill slot is out of range.
     */
    public static int inventorySlot(int skillSlot) {
        if (skillSlot < 1 || skillSlot > SLOT_ORDER.length) {
            throw new IllegalArgumentException("Skill slot out of range: " + skillSlot);
        }
        return SLOT_ORDER[skillSlot - 1];
    }

    /**
     * Maps an inventory position back to its skill slot number.
     *
     * @param inventorySlot The inventory slot.
     * @return The skill slot number, or 0 when the position holds no skill slot.
     */
    public static int skillSlot(int inventorySlot) {
        for (int i = 0; i < SLOT_ORDER.length; i++) {
            if (SLOT_ORDER[i] == inventorySlot) {
                return i + 1;
            }
        }
        return 0;
    }

    /**
     * The label shown on an empty slot.
     *
     * @param skillSlot The skill slot number.
     * @return The human facing label.
     */
    public static String label(int skillSlot) {
        return skillSlot == ULTIMATE_SLOT ? "Ultimate Slot" : "Skill Slot " + skillSlot;
    }

    /**
     * Whether a skill slot number is one this menu stores.
     *
     * @param skillSlot The candidate slot number.
     * @return True when the number is within range.
     */
    public static boolean isValidSlot(int skillSlot) {
        return skillSlot >= 1 && skillSlot <= SLOT_ORDER.length;
    }
}
