package io.github.mcoriax.mcidentityskill.api.model;

import java.util.Objects;

/**
 * The identity a player is currently wearing, as this plugin needs it.
 *
 * <p>Carries only what a skill decision depends on: which identity owns the
 * equipped skills, and which profession it plays. Mirrors the same record in
 * MCIdentityRune, because both add-ons ask the core plugin the same question.</p>
 *
 * @param identityUuid   The UUID of the identity, never the player's own UUID.
 * @param professionCode The profession code, normalised to lower case.
 */
public record ActiveIdentity(java.util.UUID identityUuid, String professionCode) {

    /**
     * The reserved code of the built-in base profession.
     */
    public static final String BASE_PROFESSION = "player";

    /**
     * Normalises the profession code so comparisons never depend on casing or
     * stray whitespace typed into a config file.
     *
     * @param identityUuid   The identity UUID.
     * @param professionCode The profession code.
     */
    public ActiveIdentity {
        Objects.requireNonNull(identityUuid, "identityUuid");
        professionCode = professionCode == null
                ? null
                : professionCode.trim().toLowerCase(java.util.Locale.ROOT);
    }

    /**
     * Whether this is the built-in base profession.
     *
     * <p>Informational for this plugin: unlike runes, the base profession is
     * allowed to equip skills, so callers use this for messaging rather than
     * for access control.</p>
     *
     * @return True when the identity plays the reserved base profession.
     */
    public boolean isBaseProfession() {
        return BASE_PROFESSION.equals(professionCode);
    }
}
