package io.github.mcoriax.mcidentityskills.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcengine.mclibs.common.text.ErrorText;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Base for the tools that take no arguments and answer about the calling
 * player's own equipped skills. Anyone but an online player is refused before
 * anything is read.
 */
abstract class OwnSkillsTool implements AgentTool {

    private static final String PERMISSION_PREFIX = "mcoriax.mcidentity.skill.tool.";

    private final SkillToolPort port;
    private final String name;
    private final String description;

    /**
     * Creates the tool.
     *
     * @param port        The server port the loadout is read through.
     * @param name        The name the AI calls this tool by.
     * @param description What the tool does, as shown to the AI.
     */
    OwnSkillsTool(SkillToolPort port, String name, String description) {
        this.port = Objects.requireNonNull(port, "port");
        this.name = name;
        this.description = description;
    }

    /**
     * Formats a loadout that could be read, which may hold no skills.
     *
     * @param loadout The player's loadout.
     * @return The answer text.
     */
    abstract String formatReady(SkillToolPort.Loadout loadout);

    @Override
    public final String getName() {
        return name;
    }

    @Override
    public final String getDescription() {
        return description;
    }

    @Override
    public final String getParametersJsonSchema() {
        return "{\"type\": \"object\", \"properties\": {}, \"required\": []}";
    }

    @Override
    public final List<String> getCategories() {
        return List.of("player_info", "mcidentity_skill");
    }

    @Override
    public final String getPermission() {
        return PERMISSION_PREFIX + name;
    }

    @Override
    public final CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        UUID playerUuid = caller == null ? null
                : caller.playerUuid().filter(port::isOnlinePlayer).orElse(null);
        if (playerUuid == null) {
            return CompletableFuture.completedFuture(
                    "Error: " + name + " is only available to an in-game player.");
        }
        return port.loadout(playerUuid).thenApply(this::format)
                .exceptionally(error -> "Error: " + name + " failed: " + ErrorText.of(error));
    }

    /**
     * Formats a loadout, explaining why there is none when it could not be read.
     *
     * @param loadout The player's loadout.
     * @return The answer text.
     */
    final String format(SkillToolPort.Loadout loadout) {
        return switch (loadout.state()) {
            case READY -> formatReady(loadout);
            case NO_PROFESSION -> "You are not wearing a profession, so you have no equipped skills.";
            case BASE_PROFESSION -> "You wear the base profession, which has no skills."
                    + " Choose a profession to equip skills.";
            case UNAVAILABLE -> "Error: Your equipped skills cannot be read right now. Try again shortly.";
        };
    }

    /**
     * Formats a duration in seconds.
     *
     * @param millis The duration in milliseconds.
     * @return The duration, such as {@code 4.2s}.
     */
    static String seconds(long millis) {
        return String.format(Locale.ROOT, "%.1fs", millis / 1000.0);
    }
}
