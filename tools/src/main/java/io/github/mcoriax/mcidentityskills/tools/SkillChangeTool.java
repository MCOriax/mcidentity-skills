package io.github.mcoriax.mcidentityskills.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;

/** A tool that changes skills. It always waits for a confirmation. */
final class SkillChangeTool implements AgentTool {

    static final String FAILED = "Error: The skill could not be changed right now.";

    private final String name;
    private final String description;
    private final String schema;
    private final List<String> categories;
    private final BiFunction<Map<String, Object>, ToolCaller, CompletableFuture<String>> action;

    SkillChangeTool(String name, String description, String schema, List<String> categories,
                    BiFunction<Map<String, Object>, ToolCaller, CompletableFuture<String>> action) {
        this.name = name;
        this.description = description;
        this.schema = schema;
        this.categories = categories;
        this.action = action;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getParametersJsonSchema() {
        return schema;
    }

    @Override
    public List<String> getCategories() {
        return categories;
    }

    @Override
    public String getPermission() {
        return "mcoriax.mcidentity.skill.tool." + name;
    }

    @Override
    public boolean needsConfirmation() {
        return true;
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        try {
            return action.apply(arguments, caller).exceptionally(error -> FAILED);
        } catch (IllegalArgumentException e) {
            return CompletableFuture.completedFuture("Error: " + e.getMessage());
        } catch (RuntimeException e) {
            return CompletableFuture.completedFuture(FAILED);
        }
    }
}
