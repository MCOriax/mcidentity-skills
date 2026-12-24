package io.github.mcoriax.mcidentityskills.tools;

/**
 * Reports which of the calling player's equipped skills are ready and which are
 * still cooling down.
 *
 * <p>Covers the add-on's own re-use guard only. A skill whose item sets no
 * cooldown leaves timing to MythicMobs, and this tool says so rather than
 * guessing. Read-only and self-only.</p>
 */
public final class GetMySkillCooldownsTool extends OwnSkillsTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "get_my_skill_cooldowns";

    /**
     * Creates the tool.
     *
     * @param port The server port the loadout is read through.
     */
    public GetMySkillCooldownsTool(SkillToolPort port) {
        super(port, NAME, "Reports the cooldown state of each MCIdentity skill the calling player has"
                + " equipped: whether it is ready to use or how many seconds remain."
                + " Only reports the caller's own skills. Takes no arguments.");
    }

    @Override
    String formatReady(SkillToolPort.Loadout loadout) {
        if (loadout.skills().isEmpty()) {
            return "You have no skills equipped, so nothing is cooling down.";
        }
        StringBuilder out = new StringBuilder("Skill cooldowns for your equipped skills:");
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
                out.append("cooling down, ready in ").append(seconds(skill.cooldownRemainingMillis()))
                        .append(" (cooldown ").append(skill.cooldownSeconds()).append("s)");
            } else {
                out.append("ready (cooldown ").append(skill.cooldownSeconds()).append("s)");
            }
        }
        return out.append("\nSkills cooling down: ").append(cooling).append('.').toString();
    }
}
