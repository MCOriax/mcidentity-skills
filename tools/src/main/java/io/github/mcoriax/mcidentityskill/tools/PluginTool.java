package io.github.mcoriax.mcidentityskill.tools;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Local mirror of MCAgents' {@code io.github.mcpaimon.mcagents.tools.AITool}.
 *
 * <p>The methods match that contract one for one, except that {@link #execute}
 * receives a {@link ToolCaller} instead of MCAgents' {@code AIAccount}. This
 * module does not compile against MCAgents; {@link MCAgentsToolAdapter} turns a
 * {@code PluginTool} into a real {@code AITool} at runtime.</p>
 */
public interface PluginTool {

    /**
     * @return The unique snake_case name the AI calls the tool by.
     */
    String getName();

    /**
     * @return What the tool does, written for the AI model.
     */
    String getDescription();

    /**
     * @return A valid JSON schema string describing the arguments.
     */
    String getParametersJsonSchema();

    /**
     * @return The MCAgents category IDs this tool belongs to.
     */
    List<String> getCategories();

    /**
     * The prefix of the node a tool gets when it does not name one itself.
     */
    String PERMISSION_PREFIX = "mcoriax.mcidentity.skill.tool.";

    /**
     * Gets the permission node a player needs before MCAgents offers this tool
     * to the AI or runs it for them; operators always pass and the server
     * caller is never restricted. MCAgents 6.9.0 and later read it through
     * {@link MCAgentsToolAdapter}; older versions ignore it.
     *
     * @return the node; {@value #PERMISSION_PREFIX} followed by the tool name
     *         unless the tool overrides it.
     */
    default String getPermission() {
        return PERMISSION_PREFIX + getName();
    }

    /**
     * Runs the tool.
     *
     * @param arguments The arguments parsed from the AI's function call; never null.
     * @param caller    The account the call is made for; never null.
     * @return A future completing with the text sent back to the AI.
     */
    CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller);
}
