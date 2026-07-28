package io.github.mcoriax.mcidentityskill.api.model;

/**
 * The data a skill item carries in its persistent data container.
 *
 * <p>This record is the whole of a skill item's state. Nothing about a skill is
 * stored in a database: the item is the record, so a {@code SkillData} is always
 * read back from the item in hand rather than looked up by player or identity.</p>
 *
 * <p>An instance is always well formed. The two required fields are validated on
 * construction, so a caller holding a {@code SkillData} never has to re-check
 * that a skill code or a profession is present.</p>
 *
 * @param skillCode       The MythicMobs skill ID cast when the item is used.
 * @param profession      The MCIdentity profession system code allowed to hold
 *                        and cast the item.
 * @param displayName     Human facing name shown in messages; may be null when
 *                        the item has none.
 * @param skillSkin       The model ID rendered for the skill; may be null when
 *                        the skill uses the default skin.
 * @param cooldownSeconds Local re-use guard in seconds; {@code 0} leaves
 *                        cooldown entirely to MythicMobs.
 */
public record SkillData(String skillCode, String profession, String displayName,
                        String skillSkin, int cooldownSeconds) {

    /**
     * The skin ID substituted when a skill has no specific skin set.
     */
    public static final String DEFAULT_SKIN_ID = "default";

    /**
     * Longest accepted length for any stored text value.
     *
     * <p>Item data can be authored by anyone with NBT access, so values are
     * bounded rather than trusted.</p>
     */
    public static final int MAX_VALUE_LENGTH = 128;

    /**
     * Highest accepted cooldown, one day in seconds. Larger values are clamped.
     */
    public static final int MAX_COOLDOWN_SECONDS = 86_400;

    /**
     * Normalizes and validates the stored values.
     *
     * <p>Text values are trimmed, blank optional values become null, and the
     * cooldown is clamped into range. The two required values must be present:
     * an item carrying neither a skill code nor a profession is not a usable
     * skill item, and treating a missing profession as "anyone may use this"
     * would invert the restriction this plugin exists to enforce.</p>
     *
     * @throws IllegalArgumentException if the skill code or profession is
     *                                  missing, blank, or over
     *                                  {@link #MAX_VALUE_LENGTH} characters.
     */
    public SkillData {
        skillCode = requireValue(skillCode, "skillCode");
        profession = requireValue(profession, "profession");
        displayName = optionalValue(displayName);
        skillSkin = optionalValue(skillSkin);
        cooldownSeconds = Math.clamp(cooldownSeconds, 0, MAX_COOLDOWN_SECONDS);
    }

    /**
     * Creates a skill item with no presentation data and no local cooldown.
     * @param skillCode The MythicMobs skill ID.
     * @param profession The profession allowed to use the item.
     * @return The skill data.
     */
    public static SkillData of(String skillCode, String profession) {
        return new SkillData(skillCode, profession, null, null, 0);
    }

    /**
     * Gets the name to show a player, falling back to the skill code when the
     * item carries no display name.
     * @return The display name, never null or empty.
     */
    public String displayNameOrCode() {
        return displayName == null ? skillCode : displayName;
    }

    /**
     * Gets the skin to render, substituting the default skin ID when no
     * specific skin is set.
     * @return The skin ID, never null or empty.
     */
    public String skillSkinOrDefault() {
        return skillSkin == null ? DEFAULT_SKIN_ID : skillSkin;
    }

    /**
     * Whether this skill enforces its own re-use guard on top of MythicMobs.
     * @return True when a positive cooldown is set.
     */
    public boolean hasCooldown() {
        return cooldownSeconds > 0;
    }

    /**
     * Validates a required value.
     * @param value The raw value.
     * @param field The field name used in the failure message.
     * @return The trimmed value.
     */
    private static String requireValue(String value, String field) {
        String trimmed = value == null ? null : value.trim();
        if (trimmed == null || trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " is required on a skill item");
        }
        if (trimmed.length() > MAX_VALUE_LENGTH) {
            throw new IllegalArgumentException(field + " exceeds " + MAX_VALUE_LENGTH + " characters");
        }
        return trimmed;
    }

    /**
     * Normalizes an optional value, dropping blanks and over-long values.
     * @param value The raw value.
     * @return The trimmed value, or null when absent, blank, or too long.
     */
    private static String optionalValue(String value) {
        String trimmed = value == null ? null : value.trim();
        if (trimmed == null || trimmed.isEmpty() || trimmed.length() > MAX_VALUE_LENGTH) {
            return null;
        }
        return trimmed;
    }
}
