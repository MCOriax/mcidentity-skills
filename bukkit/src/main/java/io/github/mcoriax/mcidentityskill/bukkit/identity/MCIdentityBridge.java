package io.github.mcoriax.mcidentityskill.bukkit.identity;

import io.github.mcoriax.mcidentityskill.api.IdentitySource;
import io.github.mcoriax.mcidentityskill.api.model.ActiveIdentity;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Binds the pure {@link IdentitySource} contract to the live MCIdentity plugin.
 *
 * <p>MCIdentity caches each player's active session in RAM and exposes it
 * through its provider. This bridge reads two values from that cache — the
 * identity UUID and its profession code — and nothing else. It never touches
 * MCIdentity's database, config, or item formats.</p>
 *
 * <p>The lookup is resolved reflectively through the core plugin's own
 * classloader. Bukkit's {@code depend} declaration guarantees MCIdentity is
 * loaded first and makes its classes reachable, and resolving at runtime keeps
 * this jar from having to be recompiled against every core release.</p>
 *
 * <p>Every failure path returns empty, which callers treat as "show nothing".
 * A broken integration therefore shows an empty GUI rather than another
 * identity's runes.</p>
 */
public final class MCIdentityBridge implements IdentitySource {

    /**
     * The core plugin class holding the provider singleton.
     */
    private static final String PROVIDER_CLASS = "io.github.mcoriax.mcidentity.common.MCIdentityProvider";

    /**
     * The core plugin's in-memory session registry.
     */
    private static final String MANAGER_CLASS = "io.github.mcoriax.mcidentity.common.MCIdentityManager";

    private final Logger logger;
    private final Method getSession;
    private final Method sessionIdentityUuid;
    private final Method sessionIdentityKey;
    private final Method keyProfessionCode;

    /**
     * Whether a lookup failure has already been logged, so a persistent problem
     * does not flood the console on every interaction.
     */
    private volatile boolean lookupFailureLogged;

    private MCIdentityBridge(Logger logger, Method getSession, Method sessionIdentityUuid,
                             Method sessionIdentityKey, Method keyProfessionCode) {
        this.logger = logger;
        this.getSession = getSession;
        this.sessionIdentityUuid = sessionIdentityUuid;
        this.sessionIdentityKey = sessionIdentityKey;
        this.keyProfessionCode = keyProfessionCode;
    }

    /**
     * Resolves the lookup against the loaded MCIdentity plugin.
     *
     * <p>Called once at enable time; the resolved handles are cached for the
     * lifetime of the plugin.</p>
     *
     * @param plugin     This plugin, used for its logger.
     * @param corePlugin The loaded MCIdentity plugin, used for its classloader.
     * @return An Optional containing the bound source, or empty when the core
     *         plugin does not expose the expected session cache.
     */
    public static Optional<MCIdentityBridge> resolve(Plugin plugin, Plugin corePlugin) {
        Logger logger = plugin.getLogger();
        try {
            ClassLoader loader = corePlugin.getClass().getClassLoader();
            Class<?> managerClass = Class.forName(MANAGER_CLASS, false, loader);
            Method getSession = managerClass.getMethod("getSession", UUID.class);

            // The session record exposes the identity UUID and the key that
            // carries its profession code; both are read per lookup.
            Class<?> sessionClass = Class.forName(
                    "io.github.mcoriax.mcidentity.api.model.ActiveIdentitySession", false, loader);
            Method identityUuid = sessionClass.getMethod("identityUuid");
            Method identityKey = sessionClass.getMethod("identityKey");

            Class<?> keyClass = Class.forName(
                    "io.github.mcoriax.mcidentity.api.model.IdentityKey", false, loader);
            Method professionCode = keyClass.getMethod("getProfessionCode");

            // Touch the provider class so a core that is present but not yet
            // initialised surfaces here rather than on the first player click.
            Class.forName(PROVIDER_CLASS, false, loader);

            return Optional.of(new MCIdentityBridge(
                    logger, getSession, identityUuid, identityKey, professionCode));
        } catch (ReflectiveOperationException | RuntimeException e) {
            logger.severe("Could not bind to the MCIdentity session cache ("
                    + e.getClass().getSimpleName() + ": " + e.getMessage()
                    + "). The installed MCIdentity version may be incompatible.");
            return Optional.empty();
        }
    }

    @Override
    public Optional<ActiveIdentity> activeIdentity(UUID playerUuid) {
        if (playerUuid == null) {
            return Optional.empty();
        }
        try {
            Object result = getSession.invoke(null, playerUuid);
            if (!(result instanceof Optional<?> optional) || optional.isEmpty()) {
                return Optional.empty();
            }
            Object session = optional.get();

            Object uuid = sessionIdentityUuid.invoke(session);
            if (!(uuid instanceof UUID identityUuid)) {
                return Optional.empty();
            }

            Object key = sessionIdentityKey.invoke(session);
            String profession = key == null ? null : (String) keyProfessionCode.invoke(key);

            return Optional.of(new ActiveIdentity(identityUuid, profession));
        } catch (ReflectiveOperationException | RuntimeException e) {
            logLookupFailureOnce(e);
            return Optional.empty();
        }
    }

    /**
     * Logs the first lookup failure at warning level and stays quiet afterwards.
     * @param error The failure to report.
     */
    private void logLookupFailureOnce(Throwable error) {
        if (lookupFailureLogged) {
            return;
        }
        lookupFailureLogged = true;
        logger.log(Level.WARNING, "Failed to read the active identity from MCIdentity. "
                + "Rune menus will stay empty until this is resolved. "
                + "This message is logged once.", error);
    }
}
