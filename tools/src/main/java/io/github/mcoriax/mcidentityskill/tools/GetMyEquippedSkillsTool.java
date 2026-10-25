package io.github.mcoriax.mcidentityskill.tools;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Lists the skills the calling player has equipped on their active identity.
 *
 * <p>Read-only and self-only: it takes no target argument, so it can never read
 * another player's slots. Available to every online player without a
 * permission check.</p>
 */
public final class GetMyEquippedSkillsTool implements PluginTool {

    /**
     * The tool's name as the AI calls it.
     */
    public static final String NAME = "get_my_equipped_skills";

    private final SkillToolPort port;

    /**
     * @param port Reads the player's equipped skills.
     */
    public GetMyEquippedSkillsTool(SkillToolPort port) {
        this.port = Objects.requireNonNull(port, "port");
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return "Lists the MCIdentity skills the calling player has equipped on their currently active"
                + " identity: each filled skill slot with the skill's name, MythicMobs skill code,"
                + " required profession, and cooldown, plus how many slots are still empty."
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
        return port.loadout(playerUuid).thenApply(GetMyEquippedSkillsTool::format);
    }

    /**
     * Formats a loadout for the AI.
     *
     * @param loadout The loadout.
     * @return The text.
     */
    static String format(SkillToolPort.Loadout loadout) {
        String empty = PlayerCallers.explainEmpty(loadout);
        if (empty != null) {
            return empty;
        }
        StringBuilder out = new StringBuilder()
                .append("Active identity profession: ").append(loadout.professionCode()).append('\n')
                .append("Equipped skills: ").append(loadout.skills().size())
                .append(" of ").append(loadout.slotCount()).append(" slots filled.");
        if (loadout.skills().isEmpty()) {
            return out.append("\nNo skills are equipped yet. Open the skill menu with /skill to equip one.")
                    .toString();
        }
        for (SkillToolPort.EquippedSkill skill : loadout.skills()) {
            out.append("\n- ").append(skill.slotLabel()).append(" (slot ").append(skill.slot()).append("): ");
            if (!skill.readable()) {
                out.append("an item that could not be read");
                continue;
            }
            out.append(skill.displayName() == null ? skill.skillCode() : skill.displayName())
                    .append(" [code ").append(skill.skillCode())
                    .append(", profession ").append(skill.profession());
            if (skill.cooldownSeconds() > 0) {
                out.append(", cooldown ").append(skill.cooldownSeconds()).append('s');
                out.append(skill.cooldownRemainingMillis() > 0
                        ? ", ready in " + PlayerCallers.seconds(skill.cooldownRemainingMillis())
                        : ", ready now");
            }
            out.append(']');
        }
        return out.toString();
    }
}
