package io.github.mcoriax.mcidentityskills.common;

import io.github.mcengine.mclibs.common.log.LogDraft;
import io.github.mcoriax.mcidentityskills.api.model.EquipResult;

import java.util.Locale;
import java.util.UUID;

/** Says what a change of the equipped skills writes to the log. */
public final class SkillLogEntries {

    private SkillLogEntries() {
    }

    /**
     * Describes a call of the storage.
     *
     * @param method    The function of the storage.
     * @param arguments What it was called with.
     * @param answer    What it answered; null when it answered nothing or failed.
     * @return What changed, or null when the call only reads.
     */
    public static LogDraft describe(String method, Object[] arguments, Object answer) {
        return switch (method) {
            case "equipSkill" -> LogDraft.activity("skill.equipped").player((UUID) arguments[0]).with("slot", arguments[1])
                    .with("skill", arguments[2]).with("result", answer == null || answer == EquipResult.EQUIPPED ? null
                            : answer.toString().toLowerCase(Locale.ROOT));
            default -> null;
        };
    }
}
