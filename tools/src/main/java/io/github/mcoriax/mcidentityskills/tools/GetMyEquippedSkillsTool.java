package io.github.mcoriax.mcidentityskills.tools;

/**
 * Lists the skills the calling player has equipped on their worn profession.
 *
 * <p>Read-only and self-only: it takes no target argument, so it can never read
 * another player's slots.</p>
 */
public final class GetMyEquippedSkillsTool extends OwnSkillsTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "get_my_equipped_skills";

    /**
     * Creates the tool.
     *
     * @param port The server port the loadout is read through.
     */
    public GetMyEquippedSkillsTool(SkillToolPort port) {
        super(port, NAME, "Lists the MCIdentity skills the calling player has equipped, with their worn"
                + " profession: each filled skill slot with the skill's name, MythicMobs skill code,"
                + " required profession, and cooldown, plus how many slots are still empty."
                + " Only reports the caller's own skills. Takes no arguments.");
    }

    @Override
    String formatReady(SkillToolPort.Loadout loadout) {
        StringBuilder out = new StringBuilder()
                .append("Worn profession: ").append(loadout.professionCode()).append('\n')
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
                        ? ", ready in " + seconds(skill.cooldownRemainingMillis())
                        : ", ready now");
            }
            out.append(']');
        }
        return out.toString();
    }
}
