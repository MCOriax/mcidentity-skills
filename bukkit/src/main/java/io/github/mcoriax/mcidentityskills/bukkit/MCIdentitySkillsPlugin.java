package io.github.mcoriax.mcidentityskills.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.agent.AgentServices;
import io.github.mcengine.mclibs.bukkit.agent.AgentsConfig;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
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
 * plugin before {@link #onEnable()} has checked its version.</p>
 */
public class MCIdentitySkillsPlugin extends JavaPlugin {

    /**
     * A class only MCIdentity 7.0.0 and newer have.
     */
    private static final String CORE_CLASS = "io.github.mcoriax.mcidentity.common.MCIdentityProvider";

    private static final String MYTHICMOBS = "MythicMobs";

    private volatile AgentsSettings agentsSettings = new AgentsSettings(null, null);
    private IMCIdentitySkillDB storage;
    private StorageRetry storageRetry;

    @Override
    public void onEnable() {
        if (!coreSupported(getClassLoader())) {
            getLogger().severe("MCIdentity 7.0.0 or newer is required. Update MCIdentity. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        // A disabled plugin writes config.yml, which holds the switch, and nothing else.
        saveDefaultConfig();
        if (!getConfig().getBoolean("enable", false)) {
            getLogger().warning("Plugin is disabled in config.yml. No data files were generated. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        agentsSettings = AgentsConfig.read(getConfig());
        getLogger().info("AI agent model: " + (agentsSettings.globalModel(Modality.TEXT)
                ? "global (MCAgents)" : agentsSettings.model(Modality.TEXT)));

        PlatformScheduler scheduler = PlatformSchedulers.create(this);
        if (!startStorage(scheduler)) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        MCIdentityProvider identity = getServer().getServicesManager().load(MCIdentityProvider.class);
        if (identity == null) {
            getLogger().severe("MCIdentity is not enabled. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        startServices(scheduler, identity);
        getLogger().info("MCIdentitySkillsPlugin has been enabled!");
    }

    @Override
    public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        if (storageRetry != null) {
            storageRetry.stop();
        }
        if (storage != null) {
            storage.shutdown();
        }
        getLogger().info("MCIdentitySkillsPlugin has been disabled!");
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
        String type = getConfig().getString("database.type", "sqlite");
        try {
            storage = SkillStorageFactory.create(type,
                    DatabaseOptions.read(getConfig(), getDataFolder(), type, "mcidentityskill.db"));
        } catch (IllegalArgumentException e) {
            getLogger().severe(e.getMessage()
                    + " (supported: sqlite, mysql, postgresql, mongodb, central). Disabling...");
            return false;
        }
        storageRetry = new StorageRetry(scheduler, getLogger(), type, "prepared the equipped skills",
                storage::initializeSchema);
        storageRetry.start();
        return true;
    }

    private void startServices(PlatformScheduler scheduler, MCIdentityProvider identity) {
        if (!getServer().getPluginManager().isPluginEnabled(MYTHICMOBS)) {
            getLogger().warning("Optional plugin " + MYTHICMOBS + " was not found. The plugin stays enabled,"
                    + " but only custom skills from other plugins can be cast until it is installed.");
        }
        ProfessionSource professions = identity::getActiveProfession;
        SkillItemCodec codec = new SkillItemCodec(new SkillItemKeys());
        MythicSkillCaster caster = new MythicSkillCaster(getLogger(),
                () -> getServer().getPluginManager().isPluginEnabled(MYTHICMOBS));
        SkillEquipService equips = new SkillEquipService(professions, storage, codec, scheduler);
        SkillHandlers handlers = new SkillHandlers(getLogger());
        SkillCooldowns cooldowns = new SkillCooldowns();
        MCIdentitySkillsProvider provider = new MCIdentitySkillsProvider(storage,
                new BukkitSkillServer(scheduler, codec, equips), new DefaultSkillAccessPolicy(professions),
                handlers, cooldowns);
        MCIdentitySkillService skills = new MCIdentitySkillService(this, codec, provider, handlers, cooldowns, caster);
        SkillMenu menu = new SkillMenu(equips, provider, scheduler);

        PluginCommand command = getCommand("skill");
        command.setExecutor(new MCIdentitySkillCommand(skills, caster, provider, menu, scheduler));
        command.setTabCompleter(new MCIdentitySkillTabCompleter());
        register(new SkillGuiListener(provider, codec, menu, scheduler));
        register(new SkillEquipListener(skills));
        register(new SkillUseListener(skills));
        register(new SkillPlaceListener(skills));

        BukkitSkillToolPort port = new BukkitSkillToolPort(this, professions, provider);
        AgentServices.register(this, List.of(new GetMyEquippedSkillsTool(port), new GetMySkillCooldownsTool(port)));
        getServer().getServicesManager().register(MCIdentitySkillsProvider.class, provider, this,
                ServicePriority.Normal);
    }

    private void register(Listener listener) {
        getServer().getPluginManager().registerEvents(listener, this);
    }

    /**
     * Gets the {@code agents} block as configured.
     *
     * @return The settings; {@code global} values are not resolved.
     */
    public AgentsSettings getAgentsSettings() {
        return agentsSettings;
    }

    /**
     * Gets the text model this plugin's agent work runs on.
     *
     * @return The model id, empty when it is {@code global} and MCAgents is not running.
     */
    public String getAgentsModel() {
        return agentsSettings.resolveModel(Modality.TEXT, AgentServices.find(this));
    }

    /**
     * Gets the OpenRouter API key this plugin's agent work runs on.
     *
     * @return The key, empty when it is {@code global} and MCAgents is not running.
     */
    public String getAgentsToken() {
        return agentsSettings.resolveToken(AgentServices.find(this));
    }
}
