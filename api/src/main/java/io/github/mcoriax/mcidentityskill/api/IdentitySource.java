package io.github.mcoriax.mcidentityskill.api;

import io.github.mcoriax.mcidentityskill.api.model.ActiveIdentity;

import java.util.Optional;
import java.util.UUID;

/**
 * Resolves the identity a player is currently wearing.
 *
 * <p>The one thing this plugin needs from MCIdentity. Kept as an interface so
 * the storage and GUI layers never reach into the core plugin directly, and so
 * tests can supply a fixed identity without a running server.</p>
 */
@FunctionalInterface
public interface IdentitySource {

    /**
     * Looks up the identity a player is wearing.
     *
     * @param playerUuid The player's own UUID.
     * @return The active identity, or empty when the player wears none or the
     *         core plugin could not be reached.
     */
    Optional<ActiveIdentity> activeIdentity(UUID playerUuid);
}
