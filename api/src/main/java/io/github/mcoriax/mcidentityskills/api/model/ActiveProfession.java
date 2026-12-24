package io.github.mcoriax.mcidentityskills.api.model;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * The profession a player is currently wearing, as this plugin needs it.
 *
 * <p>Carries only what a skill decision depends on: which player owns the
 * equipped skills, and which profession they wear. Since MCIdentity 5.0.0 a
 * player has one character, keyed by their own UUID, and wears one profession
 * at a time.</p>
 *
 * @param playerUuid     The player's own UUID, which keys their equipped skills.
 * @param professionCode The worn profession code, normalised to lower case.
 */
public record ActiveProfession(UUID playerUuid, String professionCode) {

    /**
     * The reserved code of the built-in base profession.
     */
    public static final String BASE_PROFESSION = "player";

    /**
     * Normalises the profession code so comparisons never depend on casing or
     * stray whitespace typed into a config file.
     *
     * @param playerUuid     The player's UUID.
     * @param professionCode The profession code.
     */
    public ActiveProfession {
        Objects.requireNonNull(playerUuid, "playerUuid");
        professionCode = professionCode == null
                ? null
                : professionCode.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Whether this is the built-in base profession.
     *
     * <p>Access control, not messaging. The base profession is the one every
     * player starts with and owns no skills at all: while it is worn a skill
     * item cannot be equipped or used, and the skill menu does not open.
     * Skills belong to a chosen profession, so a player wears one first.</p>
     *
     * @return True when the player wears the reserved base profession.
     */
    public boolean isBaseProfession() {
        return BASE_PROFESSION.equals(professionCode);
    }
}
