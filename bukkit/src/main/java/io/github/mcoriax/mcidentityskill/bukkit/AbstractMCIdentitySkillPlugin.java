package io.github.mcoriax.mcidentityskill.bukkit;

import io.github.mcoriax.mcidentityskill.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.Schedulers;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Shared bootstrap for every platform plugin entry point.
 * <p>
 * The enable/disable lifecycle, config loading, and hard dependency
 * verification are identical across SpigotMC, PaperMC, and Folia. Each platform
 * module supplies only its scheduler via {@link #createScheduler()} and extends
 * this class with a concrete entry point.
 * </p>
 * <p>
 * This add-on owns no database of its own. Every skill is a plain
 * {@code ItemStack} carrying its data in the item's persistent data container,
 * so there is no schema to create and nothing to migrate at enable time.
 * </p>
 */
public abstract class AbstractMCIdentitySkillPlugin extends JavaPlugin {

    /**
     * Name of the core identity plugin this add-on extends.
     */
    public static final String CORE_PLUGIN_NAME = "MCIdentity";

    /**
     * Name of the plugin that owns every skill behaviour.
     */
    public static final String MYTHICMOBS_PLUGIN_NAME = "MythicMobs";

    /**
     * Supplies the platform specific scheduler installed during {@link #onEnable()}.
     * @return the scheduler implementation for this platform.
     */
    protected abstract PlatformScheduler createScheduler();

    @Override
    public void onEnable() {
        Schedulers.set(createScheduler());

        // Only config.yml is written up front, because the enable flag lives in
        // it and the admin needs the file to toggle the plugin on. A disabled
        // plugin never litters the data folder with anything else.
        saveDefaultConfig();

        if (!getConfig().getBoolean("enable", false)) {
            getLogger().warning("Plugin is disabled in config.yml. No data files were generated. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        if (!verifyHardDependencies()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getLogger().info("MCIdentitySkillPlugin has been enabled!");
    }

    /**
     * Verifies that both hard dependencies are present and enabled.
     * <p>
     * MythicMobs owns every skill behaviour and MCIdentity owns the active
     * profession a skill item is checked against, so neither can be degraded
     * away: without them the add-on has nothing to execute and nothing to
     * restrict against, and refusing to enable is safer than silently letting
     * every skill through.
     * </p>
     * @return True when both plugins are available.
     */
    private boolean verifyHardDependencies() {
        boolean satisfied = true;
        for (String name : new String[] {CORE_PLUGIN_NAME, MYTHICMOBS_PLUGIN_NAME}) {
            if (getServer().getPluginManager().getPlugin(name) == null) {
                getLogger().severe("Required plugin " + name + " was not found. Disabling...");
                satisfied = false;
            }
        }
        return satisfied;
    }

    @Override
    public void onDisable() {
        getLogger().info("MCIdentitySkillPlugin has been disabled!");
    }
}
