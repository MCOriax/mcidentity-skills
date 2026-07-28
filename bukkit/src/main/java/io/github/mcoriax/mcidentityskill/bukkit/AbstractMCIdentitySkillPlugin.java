package io.github.mcoriax.mcidentityskill.bukkit;

import io.github.mcoriax.mcidentityskill.api.ProfessionSource;
import io.github.mcoriax.mcidentityskill.bukkit.commands.MCIdentitySkillCommand;
import io.github.mcoriax.mcidentityskill.bukkit.identity.MCIdentityProfessionSource;
import io.github.mcoriax.mcidentityskill.bukkit.listeners.SkillEquipListener;
import io.github.mcoriax.mcidentityskill.bukkit.listeners.SkillPlaceListener;
import io.github.mcoriax.mcidentityskill.bukkit.listeners.SkillUseListener;
import io.github.mcoriax.mcidentityskill.bukkit.mythic.MythicSkillCaster;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemKeys;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityskill.bukkit.tabcompleter.MCIdentitySkillTabCompleter;
import io.github.mcoriax.mcidentityskill.common.DefaultSkillAccessPolicy;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;

/**
 * Shared bootstrap for every platform plugin entry point.
 * <p>
 * The enable/disable lifecycle, config loading, hard dependency verification,
 * and the wiring of the codec, policy, and MythicMobs bridge are identical
 * across SpigotMC, PaperMC, and Folia. Each platform module supplies only its
 * scheduler via {@link #createScheduler()} and extends this class with a
 * concrete entry point.
 * </p>
 * <p>
 * This add-on owns no database. Every skill is a plain {@code ItemStack}
 * carrying its data in the item's persistent data container, so there is no
 * schema to create, nothing to load at enable time, and no cold-boot window.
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
     * The runtime facade shared by the listeners and the command; null until
     * enable has wired it.
     */
    private MCIdentitySkillService service;

    /**
     * Supplies the platform specific scheduler installed during {@link #onEnable()}.
     * @return the scheduler implementation for this platform.
     */
    protected abstract PlatformScheduler createScheduler();

    /**
     * Gets the runtime facade performing skill item checks and casts.
     * @return The service, or null when the plugin failed to enable.
     */
    public MCIdentitySkillService getSkillService() {
        return service;
    }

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

        Plugin corePlugin = getServer().getPluginManager().getPlugin(CORE_PLUGIN_NAME);
        if (!verifyHardDependencies(corePlugin)) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        Optional<MCIdentityProfessionSource> professionSource =
                MCIdentityProfessionSource.resolve(this, corePlugin);
        if (professionSource.isEmpty()) {
            getLogger().severe("Cannot enforce the profession restriction without MCIdentity. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        MythicSkillCaster caster = new MythicSkillCaster(getLogger());
        service = createService(professionSource.get(), caster);

        getCommand("skill").setExecutor(new MCIdentitySkillCommand(service, caster));
        getCommand("skill").setTabCompleter(new MCIdentitySkillTabCompleter());

        getServer().getPluginManager().registerEvents(new SkillEquipListener(service), this);
        getServer().getPluginManager().registerEvents(new SkillUseListener(service), this);
        getServer().getPluginManager().registerEvents(new SkillPlaceListener(service), this);

        getLogger().info("MCIdentitySkillPlugin has been enabled!");
    }

    /**
     * Wires the codec, the access policy, and the MythicMobs bridge together.
     * @param professionSource The bound lookup of a player's active profession.
     * @param caster The bridge that hands allowed skills to MythicMobs.
     * @return The runtime facade.
     */
    private MCIdentitySkillService createService(ProfessionSource professionSource, MythicSkillCaster caster) {
        SkillItemCodec codec = new SkillItemCodec(new SkillItemKeys(this));
        return new MCIdentitySkillService(this, codec,
                new DefaultSkillAccessPolicy(professionSource), caster);
    }

    /**
     * Verifies that both hard dependencies are present.
     * <p>
     * MythicMobs owns every skill behaviour and MCIdentity owns the active
     * profession a skill item is checked against, so neither can be degraded
     * away: without them the add-on has nothing to execute and nothing to
     * restrict against, and refusing to enable is safer than silently letting
     * every skill through.
     * </p>
     * @param corePlugin The resolved MCIdentity plugin, or null when absent.
     * @return True when both plugins are available.
     */
    private boolean verifyHardDependencies(Plugin corePlugin) {
        boolean satisfied = true;
        if (corePlugin == null) {
            getLogger().severe("Required plugin " + CORE_PLUGIN_NAME + " was not found. Disabling...");
            satisfied = false;
        }
        if (getServer().getPluginManager().getPlugin(MYTHICMOBS_PLUGIN_NAME) == null) {
            getLogger().severe("Required plugin " + MYTHICMOBS_PLUGIN_NAME + " was not found. Disabling...");
            satisfied = false;
        }
        return satisfied;
    }

    @Override
    public void onDisable() {
        service = null;
        getLogger().info("MCIdentitySkillPlugin has been disabled!");
    }
}
