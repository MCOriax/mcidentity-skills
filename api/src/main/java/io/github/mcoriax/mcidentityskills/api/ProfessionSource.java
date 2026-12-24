package io.github.mcoriax.mcidentityskills.api;

import java.util.Optional;
import java.util.UUID;

/**
 * Supplies the profession of a player's currently worn profession.
 *
 * <p>This is the whole of what MCIdentitySkills reads from the core MCIdentity
 * plugin. Keeping it behind a pure Java interface lets the restriction logic be
 * tested without a running server, and keeps the core plugin's types out of the
 * {@code api} and {@code common} modules.</p>
 *
 * <p>Implementations must be cheap enough to call inside an event handler: the
 * live binding is a synchronous, RAM-only read from MCIdentity's session cache,
 * never a database query.</p>
 */
@FunctionalInterface
public interface ProfessionSource {

    /**
     * Gets the profession system code of the player's worn profession.
     *
     * <p>Returns empty when the player has no active session — offline, between
     * profession swaps, or when the core plugin could not be reached. Callers must
     * treat empty as "cannot be proven allowed" and deny.</p>
     *
     * @param playerUuid The UUID of the player.
     * @return An Optional containing the active profession system code, or empty
     *         if there is none.
     */
    Optional<String> activeProfession(UUID playerUuid);
}
