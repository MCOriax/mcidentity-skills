package io.github.mcoriax.mcidentityskills.common;

/**
 * The persistent data container key names used on a skill item.
 *
 * <p>Every key this plugin writes is named here exactly once. Listeners,
 * commands, and the codec reference these constants rather than string literals,
 * so a key can never be misspelled in one place and correct in another, and the
 * documented layout can be checked against a single source.</p>
 *
 * <p>The names are deliberately plain: the Bukkit layer namespaces them to this
 * plugin when it builds the actual keys, which is what keeps them from
 * colliding with another plugin's data or with a vanilla tag.</p>
 */
public final class SkillKeys {

    /**
     * The MythicMobs skill ID cast when the item is used. Required.
     */
    public static final String SKILL_CODE = "skill_code";

    /**
     * The MCIdentityProfessions profession system code allowed to hold and cast the item.
     * Required.
     */
    public static final String PROFESSION = "profession";

    /**
     * Human facing name shown in messages. Optional.
     */
    public static final String DISPLAY_NAME = "display_name";

    /**
     * The model ID rendered for the skill. Optional.
     */
    public static final String SKILL_SKIN = "skill_skin";

    /**
     * Local re-use guard in seconds. Optional.
     */
    public static final String COOLDOWN_SECONDS = "cooldown_seconds";

    /**
     * The seal that proves this plugin wrote the other values. Required.
     */
    public static final String SEAL = "seal";

    private SkillKeys() {
    }
}
