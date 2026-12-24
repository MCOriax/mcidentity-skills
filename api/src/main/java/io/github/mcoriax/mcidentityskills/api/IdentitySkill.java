package io.github.mcoriax.mcidentityskills.api;

import io.github.mcoriax.mcidentityskills.api.model.SkillData;

import java.util.UUID;

/**
 * A custom skill another plugin brings. Register it with
 * {@code MCIdentitySkillsProvider#registerSkill}; a skill item whose skill code
 * equals {@link #id()} then runs it instead of a MythicMobs skill.
 */
public interface IdentitySkill {

    /**
     * The skill code that selects this skill. Letter case and surrounding
     * whitespace are ignored. Read once, at registration.
     *
     * @return the id, not blank
     */
    String id();

    /**
     * Casts the skill. Profession and cooldown have already been checked. Called
     * on the thread that owns the caster, so do not block.
     *
     * @param casterUuid the casting player
     * @param skill      what the used item defines
     * @return true when the skill was cast, which starts the item's cooldown
     */
    boolean cast(UUID casterUuid, SkillData skill);
}
