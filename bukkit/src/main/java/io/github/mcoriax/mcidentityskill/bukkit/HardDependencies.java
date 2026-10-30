package io.github.mcoriax.mcidentityskill.bukkit;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;

import java.util.logging.Logger;

/**
 * Checks the plugins this add-on cannot run without.
 *
 * <p>MythicMobs owns every skill behaviour and MCIdentity owns the active
 * profession a skill item is checked against, so neither can be degraded
 * away: without them the add-on has nothing to execute and nothing to
 * restrict against, and refusing to enable is safer than silently letting
 * every skill through.</p>
 */
final class HardDependencies {

    /**
     * The core class whose presence proves the shared scheduler types exist.
     * Held as a string so naming it never loads it.
     */
    private static final String CORE_SCHEDULER_CLASS =
            "io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler";

    private HardDependencies() {
    }

    /**
     * Whether the core plugin visible to the given class loader exports the
     * scheduler types this add-on shares with it.
     *
     * @param loader The class loader to probe, normally this plugin's own.
     * @return True when {@code PlatformScheduler} can be found, false on a core
     *         older than {@value AbstractMCIdentitySkillPlugin#MINIMUM_CORE_VERSION}.
     */
    static boolean coreSchedulerAvailable(ClassLoader loader) {
        try {
            Class.forName(CORE_SCHEDULER_CLASS, false, loader);
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    /**
     * Verifies that both hard dependencies are present, logging each one missing.
     *
     * @param corePlugin    The resolved MCIdentity plugin, or null when absent.
     * @param pluginManager The server's plugin manager.
     * @param logger        The add-on's logger.
     * @return True when both plugins are available.
     */
    static boolean verify(Plugin corePlugin, PluginManager pluginManager, Logger logger) {
        boolean satisfied = true;
        if (corePlugin == null) {
            logger.severe("Required plugin " + AbstractMCIdentitySkillPlugin.CORE_PLUGIN_NAME
                    + " was not found. Disabling...");
            satisfied = false;
        }
        if (pluginManager.getPlugin(AbstractMCIdentitySkillPlugin.MYTHICMOBS_PLUGIN_NAME) == null) {
            logger.severe("Required plugin " + AbstractMCIdentitySkillPlugin.MYTHICMOBS_PLUGIN_NAME
                    + " was not found. Disabling...");
            satisfied = false;
        }
        return satisfied;
    }
}
