package io.github.mcoriax.mcidentityskills.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.agent.AgentServices;
import io.github.mcengine.mclibs.bukkit.agent.AgentsConfig;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcoriax.mcidentity.bukkit.config.DatabaseOptions;
import io.github.mcoriax.mcidentity.bukkit.storage.StorageRetry;
import io.github.mcoriax.mcidentity.common.MCIdentityManager;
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
import org.bukkit.command.PluginCommand;
import org.bukkit.event.Listener;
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
     * A class only MCIdentity 6.0.0 and newer have.
     */
    private static final String CORE_CLASS = "io.github.mcoriax.mcidentity.bukkit.storage.StorageRetry";

    private static final String MYTHICMOBS = "MythicMobs";

    private volatile AgentsSettings agentsSettings = new AgentsSettings(null, null);
    private IMCIdentitySkillDB storage;
    private StorageRetry storageRetry;

    @Override
    public void onEnable() {
        if (!coreSupported(getClassLoader())) {
            getLogger().severe("MCIdentity 6.0.0 or newer is required. Update MCIdentity. Disabling...");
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
        startServices(scheduler);
        getLogger().info("MCIdentitySkillsPlugin has been enabled!");
    }

    @Override
    public void onDisable() {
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
     * @return True on MCIdentity 6.0.0 or newer.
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

    private void startServices(PlatformScheduler scheduler) {
        if (!getServer().getPluginManager().isPluginEnabled(MYTHICMOBS)) {
            getLogger().warning("Optional plugin " + MYTHICMOBS + " was not found. The plugin stays enabled,"
                    + " but skill items cannot be cast until it is installed.");
        }
        ProfessionSource professions = playerUuid -> MCIdentityManager.getActiveProfession(playerUuid);
        SkillItemCodec codec = new SkillItemCodec(new SkillItemKeys());
        MythicSkillCaster caster = new MythicSkillCaster(getLogger(),
                () -> getServer().getPluginManager().isPluginEnabled(MYTHICMOBS));
        MCIdentitySkillService skills = new MCIdentitySkillService(this, codec,
                new DefaultSkillAccessPolicy(professions), caster);
        SkillEquipService equips = new SkillEquipService(professions, storage, codec, scheduler);
        SkillMenu menu = new SkillMenu(equips, scheduler);

        PluginCommand command = getCommand("skill");
        command.setExecutor(new MCIdentitySkillCommand(skills, caster, equips, menu, scheduler));
        command.setTabCompleter(new MCIdentitySkillTabCompleter());
        register(new SkillGuiListener(equips, codec, menu, scheduler));
        register(new SkillEquipListener(skills));
        register(new SkillUseListener(skills));
        register(new SkillPlaceListener(skills));

        BukkitSkillToolPort port = new BukkitSkillToolPort(this, scheduler, skills, equips);
        AgentServices.register(this, List.of(new GetMyEquippedSkillsTool(port), new GetMySkillCooldownsTool(port)));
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
