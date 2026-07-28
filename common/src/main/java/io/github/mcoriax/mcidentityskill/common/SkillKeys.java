package io.github.mcoriax.mcidentityskill.common;

import java.util.Set;

/**
 * The allow-list of persistent data container key names used on a skill item.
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
     * The MCIdentity profession system code allowed to hold and cast the item.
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
     * The keys an item must carry to be a usable skill item.
     */
    public static final Set<String> REQUIRED = Set.of(SKILL_CODE, PROFESSION);

    /**
     * Every key this plugin recognises.
     */
    public static final Set<String> ALL = Set.of(
            SKILL_CODE, PROFESSION, DISPLAY_NAME, SKILL_SKIN, COOLDOWN_SECONDS);

    private SkillKeys() {
    }

    /**
     * Whether a key name is one this plugin recognises.
     * @param key The key name to check.
     * @return True when the key is in the allow-list.
     */
    public static boolean isValid(String key) {
        return key != null && ALL.contains(key);
    }

    /**
     * Whether a key name is mandatory on a skill item.
     * @param key The key name to check.
     * @return True when the key must be present.
     */
    public static boolean isRequired(String key) {
        return key != null && REQUIRED.contains(key);
    }
}
