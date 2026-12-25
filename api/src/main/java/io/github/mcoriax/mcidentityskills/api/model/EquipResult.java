package io.github.mcoriax.mcidentityskills.api.model;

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
    STORAGE_FAILED,
    /**
     * Storage failed in the middle of the write, so nobody knows whether the slot
     * holds the item. It is not given back; the server log holds it.
     */
    STORAGE_UNCLEAR,

    /**
     * The player is not online.
     */
    PLAYER_OFFLINE
}
