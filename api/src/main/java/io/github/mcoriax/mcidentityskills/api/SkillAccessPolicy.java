package io.github.mcoriax.mcidentityskills.api;

import io.github.mcoriax.mcidentityskills.api.model.SkillAccessResult;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;

import java.util.UUID;

/**
 * Decides whether a player may equip or use a skill item.
 *
 * <p>The rule is the same for both actions, so both go through this one call:
 * a player may hold and cast a skill item only while the profession of their
 * worn MCIdentityProfessions profession matches the profession stored on the item.</p>
 */
@FunctionalInterface
public interface SkillAccessPolicy {

    /**
     * Evaluates a player against a skill item.
     *
     * @param playerUuid The UUID of the player attempting the action.
     * @param skill      The skill data read from the item, or null when the item
     *                   carries skill keys that could not be parsed.
     * @return The outcome, including the required and active professions so the
     *         caller can explain a denial.
     */
    SkillAccessResult evaluate(UUID playerUuid, SkillData skill);
}
