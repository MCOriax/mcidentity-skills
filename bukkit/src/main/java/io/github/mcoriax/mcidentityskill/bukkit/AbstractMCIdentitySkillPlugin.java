package io.github.mcoriax.mcidentityskill.bukkit;

import io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskill.api.ProfessionSource;
import io.github.mcoriax.mcidentityskill.bukkit.bridge.mcagents.MCAgentsToolRegistrar;
import io.github.mcoriax.mcidentityskill.bukkit.commands.MCIdentitySkillCommand;
import io.github.mcoriax.mcidentityskill.bukkit.config.AgentsSettings;
import io.github.mcoriax.mcidentityskill.bukkit.config.MCAgentsGlobal;
import io.github.mcoriax.mcidentityskill.bukkit.identity.MCIdentityBridge;
import io.github.mcoriax.mcidentityskill.bukkit.identity.MCIdentityProfessionSource;
import io.github.mcoriax.mcidentityskill.common.MCIdentitySkillStorageManager;
import io.github.mcoriax.mcidentityskill.common.MCIdentitySkillStorageProvider;
import io.github.mcoriax.mcidentityskill.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskill.bukkit.listeners.SkillEquipListener;
import io.github.mcoriax.mcidentityskill.bukkit.listeners.SkillGuiListener;
import io.github.mcoriax.mcidentityskill.bukkit.listeners.SkillPlaceListener;
import io.github.mcoriax.mcidentityskill.bukkit.listeners.SkillUseListener;
import io.github.mcoriax.mcidentityskill.bukkit.mythic.MythicSkillCaster;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemKeys;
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
     * Lowest core plugin version this add-on can run on.
     *
     * <p>MCIdentity 4.2.0 is the first release that exports the scheduler types
     * ({@code PlatformScheduler}, {@code PlatformTask},
     * {@code BukkitPlatformScheduler}) this add-on shares with the core instead
     * of carrying its own copies. An older core lacks them, so the add-on refuses
     * to enable rather than failing later with a class-loading error.</p>
     */
    public static final String MINIMUM_CORE_VERSION = "4.2.0";

    /**
     * The core class whose presence proves the shared scheduler types exist.
     * Held as a string so naming it never loads it.
     */
    private static final String CORE_SCHEDULER_CLASS =
            "io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler";

    /**
     * The runtime facade shared by the listeners and the command; null until
     * enable has wired it.
     */
    private MCIdentitySkillService service;

    /**
     * Equipped-skill storage, wired at enable time; null when disabled.
     */
    private IMCIdentitySkillDB database;

    /**
     * The equip rules and slot reads, wired at enable time; null when disabled.
     */
    private SkillEquipService equipService;

    /**
     * The {@code agents} block of {@code config.yml}, read on enable; both
     * values {@value AgentsSettings#GLOBAL} until then.
     */
    private volatile AgentsSettings agentsSettings = new AgentsSettings(null, null);

    /**
     * Gets the {@code agents} block as configured, with {@code global} values
     * left unresolved.
     * @return The agents settings read on enable.
     */
    public AgentsSettings getAgentsSettings() {
        return agentsSettings;
    }

    /**
     * Gets the AI model this plugin's agent work runs on: {@code agents.text},
     * or MCAgents' own when it is {@code global}.
     * @return The model id, blank when it is global and MCAgents has none.
     */
    public String getAgentsModel() {
        return agentsSettings.resolveModel(AgentsSettings.Modality.TEXT, new MCAgentsGlobal());
    }

    /**
     * Gets the OpenRouter API key this plugin's agent work runs on:
     * {@code agents.token}, or MCAgents' own when it is {@code global}.
     * @return The key, blank when it is global and MCAgents has none.
     */
    public String getAgentsToken() {
        return agentsSettings.resolveToken(new MCAgentsGlobal());
    }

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
        if (!coreSchedulerAvailable(getClassLoader())) {
            getLogger().severe(CORE_PLUGIN_NAME + " " + MINIMUM_CORE_VERSION + " or newer is required:"
                    + " the installed " + CORE_PLUGIN_NAME + " does not export the shared scheduler."
                    + " Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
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

        agentsSettings = AgentsSettings.read(getConfig());
        getLogger().info("AI agent model: " + (agentsSettings.globalModel(AgentsSettings.Modality.TEXT)
                ? "global (MCAgents)" : agentsSettings.model(AgentsSettings.Modality.TEXT)));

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

        // Equipped skills need the identity itself, not just its profession, so
        // the storage layer binds to the core's session cache separately.
        MCIdentityBridge.resolve(this, corePlugin).ifPresentOrElse(identitySource -> {
            database = setupDatabase();
            equipService = new SkillEquipService(
                    identitySource, new MCIdentitySkillStorageProvider(database), service.codec());
            // The menu is also the equip surface, so the listener needs the
            // equip rules; without storage there is nothing for it to write to.
            getServer().getPluginManager().registerEvents(
                    new SkillGuiListener(equipService, service.codec()), this);
        }, () -> getLogger().severe(
                "Could not bind to the MCIdentity session cache; equipped skills are unavailable."));

        getCommand("skill").setExecutor(new MCIdentitySkillCommand(service, caster, equipService));
        getCommand("skill").setTabCompleter(new MCIdentitySkillTabCompleter());

        getServer().getPluginManager().registerEvents(new SkillEquipListener(service), this);
        getServer().getPluginManager().registerEvents(new SkillUseListener(service), this);
        getServer().getPluginManager().registerEvents(new SkillPlaceListener(service), this);

        // Optional: offers read-only AI tools to MCAgents when it is installed.
        // Any failure there is logged once and never stops this plugin.
        MCAgentsToolRegistrar.register(this);

        getLogger().info("MCIdentitySkillPlugin has been enabled!");
    }

    /**
     * Builds the storage backend named in the config and creates its schema.
     *
     * <p>Schema creation is fire-and-forget here: it completes exceptionally on
     * failure, which is logged, and every read falls back to an empty result, so
     * a database that is briefly unreachable degrades to "no skills equipped"
     * rather than stopping the server from starting.</p>
     *
     * @return The configured backend.
     */
    private IMCIdentitySkillDB setupDatabase() {
        String type = getConfig().getString("database.type", "sqlite");
        MCIdentitySkillStorageManager.Settings settings = new MCIdentitySkillStorageManager.Settings(
                new java.io.File(getDataFolder(),
                        getConfig().getString("database.sqlite.file", "mcidentityskill.db")).getAbsolutePath(),
                getConfig().getString("database.mysql.host", "localhost"),
                getConfig().getInt("database.mysql.port", 3306),
                getConfig().getString("database.mysql.database", "mcidentityskill"),
                getConfig().getString("database.mysql.username", "root"),
                getConfig().getString("database.mysql.password", ""),
                getConfig().getString("database.mongodb.uri", "mongodb://localhost:27017"),
                getConfig().getString("database.mongodb.database", "mcidentityskill"),
                getConfig().getString("central_server.url", ""),
                getConfig().getString("central_server.token", ""),
                getConfig().getInt("central_server.timeout_seconds", 10));

        IMCIdentitySkillDB created = MCIdentitySkillStorageManager.create(type, settings);
        created.initializeSchema().exceptionally(error -> {
            getLogger().severe("Could not create the skill schema: " + error.getMessage());
            return null;
        });
        return created;
    }

    /**
     * @return The equipped-skill service, or null when storage failed to wire.
     */
    public SkillEquipService getEquipService() {
        return equipService;
    }

    /**
     * Whether the core plugin visible to the given class loader exports the
     * scheduler types this add-on shares with it.
     *
     * @param loader The class loader to probe, normally this plugin's own.
     * @return True when {@code PlatformScheduler} can be found, false on a core
     *         older than {@value #MINIMUM_CORE_VERSION}.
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
        if (database != null) {
            database.shutdown();
            database = null;
        }
        equipService = null;
        service = null;
        getLogger().info("MCIdentitySkillPlugin has been disabled!");
    }
}
