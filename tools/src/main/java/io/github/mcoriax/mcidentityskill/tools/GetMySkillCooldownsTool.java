package io.github.mcoriax.mcidentityskill.tools;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Reports which of the calling player's equipped skills are ready and which are
 * still cooling down.
 *
 * <p>Covers the add-on's own re-use guard only. A skill whose item sets no
 * cooldown leaves timing to MythicMobs, and this tool says so rather than
 * guessing. Read-only and self-only.</p>
 */
public final class GetMySkillCooldownsTool implements PluginTool {

    /**
     * The tool's name as the AI calls it.
     */
    public static final String NAME = "get_my_skill_cooldowns";

    private final SkillToolPort port;

    /**
     * @param port Reads the player's equipped skills and their cooldowns.
     */
    public GetMySkillCooldownsTool(SkillToolPort port) {
        this.port = Objects.requireNonNull(port, "port");
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return "Reports the cooldown state of each skill the calling player has equipped on their active"
                + " MCIdentity identity: whether it is ready to use or how many seconds remain."
                + " Only reports the caller's own skills. Takes no arguments.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\": \"object\", \"properties\": {}, \"required\": []}";
    }

    @Override
    public List<String> getCategories() {
        return List.of("player_info", "mcidentity_skill");
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        UUID playerUuid = PlayerCallers.onlinePlayer(caller, port).orElse(null);
        if (playerUuid == null) {
            return CompletableFuture.completedFuture(PlayerCallers.refusal(NAME));
        }
        return port.loadout(playerUuid).thenApply(GetMySkillCooldownsTool::format);
    }

    /**
     * Formats the cooldown state of a loadout for the AI.
     *
     * @param loadout The loadout.
     * @return The text.
     */
    static String format(SkillToolPort.Loadout loadout) {
        String empty = PlayerCallers.explainEmpty(loadout);
        if (empty != null) {
            return empty;
        }
        if (loadout.skills().isEmpty()) {
            return "You have no skills equipped on your active identity, so nothing is cooling down.";
        }
        StringBuilder out = new StringBuilder("Skill cooldowns for your active identity:");
        int cooling = 0;
        for (SkillToolPort.EquippedSkill skill : loadout.skills()) {
            if (!skill.readable()) {
                continue;
            }
            String name = skill.displayName() == null ? skill.skillCode() : skill.displayName();
            out.append("\n- ").append(name).append(" (").append(skill.slotLabel()).append("): ");
            if (skill.cooldownSeconds() <= 0) {
                out.append("no cooldown set by this plugin; MythicMobs controls its timing");
            } else if (skill.cooldownRemainingMillis() > 0) {
                cooling++;
                out.append("cooling down, ready in ").append(PlayerCallers.seconds(skill.cooldownRemainingMillis()))
                        .append(" (cooldown ").append(skill.cooldownSeconds()).append("s)");
            } else {
                out.append("ready (cooldown ").append(skill.cooldownSeconds()).append("s)");
            }
        }
        return out.append("\nSkills cooling down: ").append(cooling).append('.').toString();
    }
}
