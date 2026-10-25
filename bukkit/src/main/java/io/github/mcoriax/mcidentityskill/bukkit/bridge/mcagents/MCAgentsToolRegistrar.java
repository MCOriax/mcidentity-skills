package io.github.mcoriax.mcidentityskill.bukkit.bridge.mcagents;

import io.github.mcoriax.mcidentityskill.bukkit.AbstractMCIdentitySkillPlugin;
import io.github.mcoriax.mcidentityskill.tools.GetMyEquippedSkillsTool;
import io.github.mcoriax.mcidentityskill.tools.GetMySkillCooldownsTool;
import io.github.mcoriax.mcidentityskill.tools.MCAgentsToolAdapter;
import io.github.mcoriax.mcidentityskill.tools.PluginTool;
import io.github.mcoriax.mcidentityskill.tools.SkillToolPort;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.List;
import java.util.logging.Logger;

/**
 * Registers this add-on's AI tools with MCAgents when MCAgents is installed.
 *
 * <p>MCAgents is optional and declared as a {@code softdepend}, so it is enabled
 * first and its classes are reachable. Everything is bound reflectively through
 * the MCAgents plugin's own class loader: {@code getProvider()} on the plugin,
 * the {@code AITool} interface, and {@code registerTool(AITool)} on the
 * provider. Nothing here is compiled against MCAgents.</p>
 *
 * <p>Safe degradation: when MCAgents is absent or disabled one info line is
 * logged; when any reflective step fails one warning is logged. In neither case
 * does the add-on itself stop working.</p>
 */
public final class MCAgentsToolRegistrar {

    /**
     * The MCAgents plugin's name.
     */
    public static final String MCAGENTS_PLUGIN_NAME = "MCAgents";

    private MCAgentsToolRegistrar() {
    }

    /**
     * The read-only tools this add-on offers.
     *
     * @param port The port the tools read through.
     * @return The tools.
     */
    public static List<PluginTool> tools(SkillToolPort port) {
        return List.of(new GetMyEquippedSkillsTool(port), new GetMySkillCooldownsTool(port));
    }

    /**
     * Registers the tools with MCAgents, if it is installed and enabled.
     *
     * @param plugin The enabled plugin whose services the tools read.
     * @return The number of tools registered.
     */
    public static int register(AbstractMCIdentitySkillPlugin plugin) {
        Logger logger = plugin.getLogger();
        Plugin mcAgents = plugin.getServer().getPluginManager().getPlugin(MCAGENTS_PLUGIN_NAME);
        if (mcAgents == null || !mcAgents.isEnabled()) {
            logger.info(MCAGENTS_PLUGIN_NAME + " not found; AI tools were not registered.");
            return 0;
        }
        try {
            Object provider = mcAgents.getClass().getMethod("getProvider").invoke(mcAgents);
            if (provider == null) {
                throw new IllegalStateException(MCAGENTS_PLUGIN_NAME + " has no provider");
            }
            Class<?> aiTool = MCAgentsToolAdapter.loadAiToolInterface(mcAgents.getClass().getClassLoader());
            Method registerTool = provider.getClass().getMethod("registerTool", aiTool);

            List<PluginTool> tools = tools(new BukkitSkillToolPort(plugin));
            for (PluginTool tool : tools) {
                registerTool.invoke(provider, MCAgentsToolAdapter.adapt(aiTool, tool));
            }
            logger.info("Registered " + tools.size() + " AI tools with " + MCAGENTS_PLUGIN_NAME + ".");
            return tools.size();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            logger.warning("Could not register AI tools with " + MCAGENTS_PLUGIN_NAME + ": "
                    + e.getClass().getSimpleName()
                    + (e.getMessage() == null ? "" : " (" + e.getMessage() + ")"));
            return 0;
        }
    }
}
