package io.github.mcoriax.mcidentityskill.bukkit;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;

import java.util.logging.Logger;

/**
 * Checks the plugins this add-on depends on.
 *
 * <p>MCIdentity owns the active profession a skill item is checked against, so
 * it cannot be degraded away: without it there is nothing to restrict against,
 * and refusing to enable is safer than silently letting every skill through.</p>
 *
 * <p>MythicMobs owns every skill behaviour but is optional: without it the
 * add-on still enables, so its data folder and config are written, and every
 * cast is refused rather than allowed. Its absence is logged as a warning.</p>
 */
final class HardDependencies {

    /**
     * The core class whose presence proves the shared scheduler types exist.
     * Held as a string so naming it never loads it.
     */
    private static final String CORE_SCHEDULER_CLASS =
            "io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler";

    /**
     * The core class whose presence proves profession wearing (MCIdentity
     * 5.0.0), where equipped skills belong to the player's own UUID. It lives
     * in the core's bukkit module, the one this add-on compiles against.
     */
    private static final String CORE_PROFESSION_CLASS =
            "io.github.mcoriax.mcidentity.bukkit.profession.ProfessionWearing";

    private HardDependencies() {
    }

    /**
     * Whether the core plugin visible to the given class loader exports the
     * scheduler types this add-on shares with it, and wears professions.
     *
     * @param loader The class loader to probe, normally this plugin's own.
     * @return True when {@code PlatformScheduler} and
     *         {@code ProfessionWearing} can be found, false on a core
     *         older than {@value AbstractMCIdentitySkillPlugin#MINIMUM_CORE_VERSION}.
     */
    static boolean coreSchedulerAvailable(ClassLoader loader) {
        try {
            Class.forName(CORE_SCHEDULER_CLASS, false, loader);
            Class.forName(CORE_PROFESSION_CLASS, false, loader);
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    /**
     * Verifies that the hard dependency is present, and warns when the optional
     * MythicMobs is missing.
     *
     * @param corePlugin    The resolved MCIdentity plugin, or null when absent.
     * @param pluginManager The server's plugin manager.
     * @param logger        The add-on's logger.
     * @return True when MCIdentity is available; MythicMobs never fails it.
     */
    static boolean verify(Plugin corePlugin, PluginManager pluginManager, Logger logger) {
        if (!mythicMobsEnabled(pluginManager)) {
            logger.warning("Optional plugin " + AbstractMCIdentitySkillPlugin.MYTHICMOBS_PLUGIN_NAME
                    + " was not found. The plugin stays enabled, but skill items cannot be cast until it is installed.");
        }
        if (corePlugin == null) {
            logger.severe("Required plugin " + AbstractMCIdentitySkillPlugin.CORE_PLUGIN_NAME
                    + " was not found. Disabling...");
            return false;
        }
        return true;
    }

    /**
     * Whether MythicMobs is installed and enabled.
     *
     * @param pluginManager The server's plugin manager.
     * @return True when MythicMobs can be called.
     */
    static boolean mythicMobsEnabled(PluginManager pluginManager) {
        return pluginManager.isPluginEnabled(AbstractMCIdentitySkillPlugin.MYTHICMOBS_PLUGIN_NAME);
    }
}
