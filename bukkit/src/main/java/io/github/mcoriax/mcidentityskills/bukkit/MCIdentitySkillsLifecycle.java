package io.github.mcoriax.mcidentityskills.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.agent.AgentCommands;
import io.github.mcengine.mclibs.bukkit.agent.AgentServices;
import io.github.mcengine.mclibs.bukkit.agent.AgentsConfig;
import io.github.mcengine.mclibs.bukkit.agent.PlayerLookupTool;
import io.github.mcengine.mclibs.bukkit.log.PluginLogs;
import io.github.mcengine.mclibs.bukkit.message.PlayerAlerts;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcengine.mclibs.bukkit.settings.PluginSettings;
import io.github.mcengine.mclibs.common.settings.SettingsStoreException;
import io.github.mcengine.mclibs.bukkit.version.PluginVersions;
import io.github.mcengine.mclibs.common.MCLibsProvider;
import io.github.mcoriax.mcidentity.bukkit.config.DatabaseOptions;
import io.github.mcoriax.mcidentity.bukkit.storage.StorageRetry;
import io.github.mcoriax.mcidentityprofessions.common.MCIdentityProfessionsProvider;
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
import io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages;
import io.github.mcoriax.mcidentityskills.common.DefaultSkillAccessPolicy;
import io.github.mcoriax.mcidentityskills.common.SkillItemKeySource;
import io.github.mcoriax.mcidentityskills.common.SkillItemSeal;
import io.github.mcoriax.mcidentityskills.common.SkillLogEntries;
import io.github.mcoriax.mcidentityskills.common.SkillStorageFactory;
import io.github.mcoriax.mcidentityskills.tools.GetMyEquippedSkillsTool;
import io.github.mcoriax.mcidentityskills.tools.SkillChangeTools;
import io.github.mcoriax.mcidentityskills.tools.GetMySkillCooldownsTool;
import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;
import io.github.mcoriax.mcidentityskills.common.SkillCooldowns;
import io.github.mcoriax.mcidentityskills.common.SkillHandlers;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.Listener;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

/**
 * The plugin class on every server: wires the services at startup and closes
 * storage at shutdown.
 *
 * <p>No signature or field may make the server load a class of the MCIdentity
 * plugin before {@link #start()} has checked its version.</p>
 */
final class MCIdentitySkillsLifecycle {

    /**
     * A class only MCIdentity 9.0.0 and newer have.
     */
    private static final String CORE_CLASS = "io.github.mcoriax.mcidentity.api.display.IdentityDisplay";

    private final JavaPlugin plugin;

    private static final String MYTHICMOBS = "MythicMobs";
    private static final String ITEM_KEY_VARIABLE = "MCIDENTITY_SKILLS_ITEM_KEY";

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
            plugin.getLogger().severe("MCIdentity 9.0.0 or newer is required. Update MCIdentity. Disabling...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }
        PluginSettings settings = PluginSettings.load(plugin, DefaultSettings.YAML);
        AgentAccess agents = AgentsConfig.access(plugin);
        plugin.getLogger().info("AI agent model: " + (agents.settings().globalModel(Modality.TEXT)
                ? "global (MCAgents)" : agents.settings().model(Modality.TEXT)));

        PlatformScheduler scheduler = PlatformSchedulers.create(plugin);
        SkillItemSeal seal = itemSeal(settings);
        if (seal == null || !startStorage(scheduler)) {
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }
        MCIdentityProfessionsProvider worn =
                plugin.getServer().getServicesManager().load(MCIdentityProfessionsProvider.class);
        if (worn == null) {
            plugin.getLogger().severe("MCIdentityProfessions is not enabled. Disabling...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }
        startServices(scheduler, worn, agents, seal);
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
     * @return True on MCIdentity 9.0.0 or newer.
     */
    static boolean coreSupported(ClassLoader loader) {
        try {
            Class.forName(CORE_CLASS, false, loader);
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    /** Without the key no skill item can be checked, so the plugin must not run. */
    private SkillItemSeal itemSeal(PluginSettings settings) {
        try {
            return new SkillItemSeal(SkillItemKeySource.load(
                    MCLibsProvider.centralSetting(plugin.getConfig().getString("skill_items.key"),
                            ITEM_KEY_VARIABLE, System::getenv),
                    key -> settings.set("skill_items.key", key)));
        } catch (IllegalArgumentException | SettingsStoreException e) {
            plugin.getLogger().log(Level.SEVERE, "The key of the skill items could not be loaded. Disabling...", e);
            return null;
        }
    }

    private boolean startStorage(PlatformScheduler scheduler) {
        String type = plugin.getConfig().getString("database.type", "sqlite");
        try {
            storage = PluginLogs.of(plugin).observe(IMCIdentitySkillDB.class, SkillStorageFactory.create(type,
                    DatabaseOptions.read(plugin.getConfig(), plugin.getDataFolder(), type, "mcidentityskill.db")),
                    SkillLogEntries::describe);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().severe(e.getMessage() + ". Disabling...");
            return false;
        }
        storageRetry = new StorageRetry(scheduler, plugin.getLogger(), type, "prepared the equipped skills",
                storage::initializeSchema);
        storageRetry.start();
        return true;
    }

    private void startServices(PlatformScheduler scheduler, MCIdentityProfessionsProvider worn, AgentAccess agents,
                               SkillItemSeal seal) {
        if (!plugin.getServer().getPluginManager().isPluginEnabled(MYTHICMOBS)) {
            plugin.getLogger().warning("Optional plugin " + MYTHICMOBS + " was not found. The plugin stays enabled,"
                    + " but only custom skills from other plugins can be cast until it is installed.");
        }
        ProfessionSource professions = worn::getActiveProfession;
        SkillItemCodec codec = new SkillItemCodec(new SkillItemKeys(), seal);
        MythicSkillCaster caster = new MythicSkillCaster(plugin.getLogger(),
                () -> plugin.getServer().getPluginManager().isPluginEnabled(MYTHICMOBS));
        SkillEquipService equips = new SkillEquipService(professions, storage, codec, scheduler);
        SkillHandlers handlers = new SkillHandlers(plugin.getLogger());
        SkillCooldowns cooldowns = new SkillCooldowns();
        MCIdentitySkillsProvider provider = new MCIdentitySkillsProvider(storage,
                new BukkitSkillServer(scheduler, codec, equips, PluginLogs.of(plugin),
                        new PlayerAlerts(plugin, SkillMessages.CHAT)), new DefaultSkillAccessPolicy(professions),
                handlers, cooldowns, agents);
        MCIdentitySkillService skills = new MCIdentitySkillService(plugin, codec, provider, handlers, cooldowns, caster,
                PluginLogs.of(plugin));
        SkillMenu menu = new SkillMenu(equips, provider, scheduler);

        PluginCommand command = plugin.getCommand("skill");
        command.setExecutor(new MCIdentitySkillCommand(skills, caster, provider, menu, scheduler));
        command.setTabCompleter(new MCIdentitySkillTabCompleter());
        PluginVersions.enable(plugin, "skill", Permissions.VERSION);
        AgentCommands.enable(plugin, "skill", "mcoriax.mcidentity.skill.command");
        PluginLogs.enable(plugin, "skill", "mcoriax.mcidentity.skill.command");
        register(new SkillGuiListener(provider, codec, menu, scheduler));
        register(new SkillEquipListener(skills));
        register(new SkillUseListener(skills));
        register(new SkillPlaceListener(skills));

        BukkitSkillToolPort port = new BukkitSkillToolPort(plugin, professions, provider);
        List<AgentTool> tools = new ArrayList<>(SkillChangeTools.all(port));
        tools.add(new GetMyEquippedSkillsTool(port));
        tools.add(new GetMySkillCooldownsTool(port));
        tools.add(PlayerLookupTool.of(plugin.getServer(), "get_player_equipped_skills",
                "List the skills one player has equipped.", "mcidentity_skill",
                "mcoriax.mcidentity.skill.tool.get_player_equipped_skills", port::describe));
        AgentServices.register(plugin, tools);
        plugin.getServer().getServicesManager().register(MCIdentitySkillsProvider.class, provider, plugin,
                ServicePriority.Normal);
    }

    private void register(Listener listener) {
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
    }
}
