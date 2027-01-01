package io.github.mcoriax.mcidentityskills.api.model;

/**
 * The outcome of checking whether a player may equip or use a skill item.
 *
 * <p>Exactly one constant allows the action; every other constant denies it.
 * The check fails closed by design — anything that prevents the plugin from
 * proving the player is allowed denies, and no state is treated as permissive
 * by default.</p>
 */
public enum SkillAccess {

    /**
     * The player's active profession matches the item's profession.
     */
    ALLOWED,

    /**
     * The item carries none of this plugin's persistent data keys. It is an
     * ordinary item and this plugin has no opinion about it.
     */
    NOT_A_SKILL_ITEM,

    /**
     * The item carries some of this plugin's keys but is missing a required one
     * or holds an unusable value. Denied rather than repaired: a missing
     * profession must never mean "anyone may use this".
     */
    MALFORMED_SKILL_ITEM,

    /**
     * The player has no active MCIdentityProfessions session cached, so there is no
     * profession to match against.
     */
    NO_ACTIVE_PROFESSION,

    /**
     * The player is playing a different profession than the item requires.
     */
    PROFESSION_MISMATCH,

    /**
     * The player's worn profession wears the reserved base profession, which
     * owns no skills at all. Denied ahead of the profession comparison, so an
     * item stamped with the base profession cannot hand skills to the player
     * every player starts with.
     */
    BASE_PROFESSION;

    /**
     * Whether this outcome permits the action.
     * @return True only for {@link #ALLOWED}.
     */
    public boolean isAllowed() {
        return this == ALLOWED;
    }
}
