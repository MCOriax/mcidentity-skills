package io.github.mcoriax.mcidentityskill.bukkit.identity;

import io.github.mcoriax.mcidentityskill.api.ProfessionSource;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Binds the pure {@link ProfessionSource} contract to the live MCIdentity
 * plugin.
 *
 * <p>MCIdentity exposes {@code IdentityProvider#getActiveProfession(UUID)}, a
 * synchronous RAM-only lookup backed by its active session cache. That single
 * call is the entire integration surface: this add-on never reads MCIdentity's
 * database, its config, or its item formats, and never writes to any of them.</p>
 *
 * <p>The lookup is resolved reflectively through the core plugin's own
 * classloader. Bukkit's {@code depend} declaration guarantees MCIdentity is
 * loaded first and makes its classes reachable, and resolving at runtime keeps
 * this jar from having to be recompiled against every core release.</p>
 *
 * <p>Every failure path returns empty, which the access policy treats as "cannot
 * be proven allowed" and denies. A broken integration therefore locks skill
 * items down rather than opening them up.</p>
 */
public final class MCIdentityProfessionSource implements ProfessionSource {

    /**
     * The core plugin class holding the provider singleton.
     */
    private static final String PROVIDER_CLASS = "io.github.mcoriax.mcidentity.common.MCIdentityProvider";

    /**
     * The static field holding the live provider instance.
     */
    private static final String INSTANCE_FIELD = "instance";

    /**
     * The lookup this add-on calls.
     */
    private static final String LOOKUP_METHOD = "getActiveProfession";

    private final Logger logger;
    private final Field instanceField;
    private final Method lookupMethod;

    /**
     * Whether a lookup failure has already been logged, so a persistent problem
     * does not flood the console on every interaction.
     */
    private volatile boolean lookupFailureLogged;

    /**
     * @param logger        Logger used for resolution and lookup failures.
     * @param instanceField The core provider's singleton field.
     * @param lookupMethod  The active profession lookup.
     */
    private MCIdentityProfessionSource(Logger logger, Field instanceField, Method lookupMethod) {
        this.logger = logger;
        this.instanceField = instanceField;
        this.lookupMethod = lookupMethod;
    }

    /**
     * Resolves the lookup against the loaded MCIdentity plugin.
     *
     * <p>Called once at enable time; the resolved handles are cached for the
     * lifetime of the plugin.</p>
     *
     * @param plugin        This plugin, used for its logger.
     * @param corePlugin    The loaded MCIdentity plugin, used for its classloader.
     * @return An Optional containing the bound source, or empty when the core
     *         plugin does not expose the expected lookup.
     */
    public static Optional<MCIdentityProfessionSource> resolve(Plugin plugin, Plugin corePlugin) {
        Logger logger = plugin.getLogger();
        try {
            Class<?> providerClass = Class.forName(
                    PROVIDER_CLASS, false, corePlugin.getClass().getClassLoader());
            Field instanceField = providerClass.getField(INSTANCE_FIELD);
            Method lookupMethod = providerClass.getMethod(LOOKUP_METHOD, UUID.class);
            return Optional.of(new MCIdentityProfessionSource(logger, instanceField, lookupMethod));
        } catch (ReflectiveOperationException | RuntimeException e) {
            logger.severe("Could not bind to the MCIdentity active profession lookup ("
                    + e.getClass().getSimpleName() + ": " + e.getMessage()
                    + "). The installed MCIdentity version may be incompatible.");
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> activeProfession(UUID playerUuid) {
        if (playerUuid == null) {
            return Optional.empty();
        }
        try {
            // Read the singleton on every call rather than caching it: the core
            // plugin replaces the instance when it reloads its storage.
            Object provider = instanceField.get(null);
            if (provider == null) {
                return Optional.empty();
            }
            Object result = lookupMethod.invoke(provider, playerUuid);
            if (result instanceof Optional<?> optional) {
                return optional
                        .filter(String.class::isInstance)
                        .map(String.class::cast);
            }
            return Optional.empty();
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
        logger.log(Level.WARNING, "Failed to read the active profession from MCIdentity. "
                + "Skill items will stay locked until this is resolved. "
                + "This message is logged once.", error);
    }
}
