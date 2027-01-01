package io.github.mcoriax.mcidentityskills.common;

import java.util.Locale;

/**
 * Matches the profession stored on a skill item against a player's active
 * profession.
 *
 * <p>Matching is case-insensitive and ignores surrounding whitespace, because
 * profession system codes are authored by hand — in the MCIdentityProfessions settings
 * files and in this plugin's item creation command — and the two spellings must
 * still line up.</p>
 *
 * <p>It is otherwise exact. There is no wildcard, no {@code any}, no prefix
 * match, and no list of alternates: a skill item belongs to exactly one
 * profession. Anything blank or absent matches nothing at all, so a stripped
 * profession can never widen access.</p>
 */
public final class ProfessionMatcher {

    private ProfessionMatcher() {
    }

    /**
     * Normalizes a profession system code for comparison and storage.
     * @param profession The raw profession code.
     * @return The trimmed, lower-cased code, or null when absent or blank.
     */
    public static String normalize(String profession) {
        if (profession == null) {
            return null;
        }
        String trimmed = profession.trim();
        return trimmed.isEmpty() ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    /**
     * Whether a player's active profession satisfies a skill item's requirement.
     * @param required The profession stored on the item.
     * @param active The profession of the player's worn profession.
     * @return True only when both are present and equal after normalization.
     */
    public static boolean matches(String required, String active) {
        String normalizedRequired = normalize(required);
        String normalizedActive = normalize(active);
        return normalizedRequired != null && normalizedRequired.equals(normalizedActive);
    }
}
