package io.github.mcoriax.mcidentityskills.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.agent.AgentServices;
import io.github.mcengine.mclibs.bukkit.agent.AgentsConfig;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcengine.mclibs.bukkit.version.PluginVersions;
import io.github.mcoriax.mcidentity.bukkit.config.DatabaseOptions;
import io.github.mcoriax.mcidentity.bukkit.storage.StorageRetry;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentityskills.api.ProfessionSource;
import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskills.bukkit.bridge.mcagents.BukkitSkillToolPort;
import io.github.mcoriax.mcidentityskills.bukkit.commands.MCIdentitySkillCommand;
import io.github.mcoriax.mcidentityskills.bukkit.gui.SkillMenu;
import io.github.mcoriax.mcidentityskills.bukkit.listeners.SkillEquipListener;
import io.github.mcoriax.mcidentityskills.bukkit.listeners.SkillGuiListener;
import io.github.mcoriax.mcidentityskills.bukkit.listeners.SkillPlaceListener;
import io.github.mcoriax.mcidentityskills.bukkit.listeners.SkillUseListener;
import io.github.mcoriax.mcidentityskills.bukkit.mythic.MythicSkillCaster;
import io.github.mcoriax.mcidentityskills.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskills.bukkit.pdc.SkillItemKeys;
import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityskills.bukkit.tabcompleter.MCIdentitySkillTabCompleter;
import io.github.mcoriax.mcidentityskills.common.DefaultSkillAccessPolicy;
import io.github.mcoriax.mcidentityskills.common.SkillStorageFactory;
import io.github.mcoriax.mcidentityskills.tools.GetMyEquippedSkillsTool;
import io.github.mcoriax.mcidentityskills.tools.GetMySkillCooldownsTool;
import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;
import io.github.mcoriax.mcidentityskills.common.SkillCooldowns;
import io.github.mcoriax.mcidentityskills.common.SkillHandlers;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.Listener;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/**
 * The plugin class on every server: wires the services at startup and closes
 * storage at shutdown.
 *
 * <p>No signature or field may make the server load a class of the MCIdentity
 * plugin before {@link #start()} has checked its version.</p>
 */
final class MCIdentitySkillsLifecycle {

    /**
     * A class only MCIdentity 7.0.0 and newer have.
     */
    private static final String CORE_CLASS = "io.github.mcoriax.mcidentity.common.MCIdentityProvider";

    private final JavaPlugin plugin;

    private static final String MYTHICMOBS = "MythicMobs";

    private IMCIdentitySkillDB storage;
    private StorageRetry storageRetry;

    /**
     * @param plugin The plugin this starts and stops.
     */
    MCIdentitySkillsLifecycle(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /** Starts the plugin. */
    void start() {
        if (!coreSupported(plugin.getClass().getClassLoader())) {
            plugin.getLogger().severe("MCIdentity 7.0.0 or newer is required. Update MCIdentity. Disabling...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }
        // A disabled plugin writes config.yml, which holds the switch, and nothing else.
        plugin.saveDefaultConfig();
        if (!plugin.getConfig().getBoolean("enable", false)) {
            plugin.getLogger().warning("Plugin is disabled in config.yml. No data files were generated. Disabling...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }
        AgentAccess agents = AgentsConfig.access(plugin);
        plugin.getLogger().info("AI agent model: " + (agents.settings().globalModel(Modality.TEXT)
                ? "global (MCAgents)" : agents.settings().model(Modality.TEXT)));

        PlatformScheduler scheduler = PlatformSchedulers.create(plugin);
        if (!startStorage(scheduler)) {
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }
        MCIdentityProvider identity = plugin.getServer().getServicesManager().load(MCIdentityProvider.class);
        if (identity == null) {
            plugin.getLogger().severe("MCIdentity is not enabled. Disabling...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }
        startServices(scheduler, identity, agents);
        plugin.getLogger().info("MCIdentitySkillsPlugin has been enabled!");
    }

    /** Stops the plugin, also after a refused or failed start. */
    void stop() {
        plugin.getServer().getServicesManager().unregisterAll(plugin);
        if (storageRetry != null) {
            storageRetry.stop();
        }
        if (storage != null) {
            storage.shutdown();
        }
        plugin.getLogger().info("MCIdentitySkillsPlugin has been disabled!");
    }

    /**
     * Whether the installed MCIdentity has the classes this plugin uses.
     *
     * @param loader The class loader to look through.
     * @return True on MCIdentity 7.0.0 or newer.
     */
    static boolean coreSupported(ClassLoader loader) {
        try {
            Class.forName(CORE_CLASS, false, loader);
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    private boolean startStorage(PlatformScheduler scheduler) {
        String type = plugin.getConfig().getString("database.type", "sqlite");
        try {
            storage = SkillStorageFactory.create(type,
                    DatabaseOptions.read(plugin.getConfig(), plugin.getDataFolder(), type, "mcidentityskill.db"));
        } catch (IllegalArgumentException e) {
            plugin.getLogger().severe(e.getMessage()
                    + " (supported: sqlite, mysql, postgresql, mongodb, central). Disabling...");
            return false;
        }
        storageRetry = new StorageRetry(scheduler, plugin.getLogger(), type, "prepared the equipped skills",
                storage::initializeSchema);
        storageRetry.start();
        return true;
    }

    private void startServices(PlatformScheduler scheduler, MCIdentityProvider identity, AgentAccess agents) {
        if (!plugin.getServer().getPluginManager().isPluginEnabled(MYTHICMOBS)) {
            plugin.getLogger().warning("Optional plugin " + MYTHICMOBS + " was not found. The plugin stays enabled,"
                    + " but only custom skills from other plugins can be cast until it is installed.");
        }
        ProfessionSource professions = identity::getActiveProfession;
        SkillItemCodec codec = new SkillItemCodec(new SkillItemKeys());
        MythicSkillCaster caster = new MythicSkillCaster(plugin.getLogger(),
                () -> plugin.getServer().getPluginManager().isPluginEnabled(MYTHICMOBS));
        SkillEquipService equips = new SkillEquipService(professions, storage, codec, scheduler);
        SkillHandlers handlers = new SkillHandlers(plugin.getLogger());
        SkillCooldowns cooldowns = new SkillCooldowns();
        MCIdentitySkillsProvider provider = new MCIdentitySkillsProvider(storage,
                new BukkitSkillServer(scheduler, codec, equips), new DefaultSkillAccessPolicy(professions),
                handlers, cooldowns, agents);
        MCIdentitySkillService skills = new MCIdentitySkillService(plugin, codec, provider, handlers, cooldowns, caster);
        SkillMenu menu = new SkillMenu(equips, provider, scheduler);

        PluginCommand command = plugin.getCommand("skill");
        command.setExecutor(new MCIdentitySkillCommand(skills, caster, provider, menu, scheduler));
        command.setTabCompleter(new MCIdentitySkillTabCompleter());
        PluginVersions.enable(plugin, "skill", Permissions.VERSION);
        register(new SkillGuiListener(provider, codec, menu, scheduler));
        register(new SkillEquipListener(skills));
        register(new SkillUseListener(skills));
        register(new SkillPlaceListener(skills));

        BukkitSkillToolPort port = new BukkitSkillToolPort(plugin, professions, provider);
        AgentServices.register(plugin, List.of(new GetMyEquippedSkillsTool(port), new GetMySkillCooldownsTool(port)));
        plugin.getServer().getServicesManager().register(MCIdentitySkillsProvider.class, provider, plugin,
                ServicePriority.Normal);
    }

    private void register(Listener listener) {
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
    }
}
