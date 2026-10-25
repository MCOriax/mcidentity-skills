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
     * Runs the tool.
     *
     * @param arguments The arguments parsed from the AI's function call; never null.
     * @param caller    The account the call is made for; never null.
     * @return A future completing with the text sent back to the AI.
     */
    CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller);
}
