package io.github.mcoriax.mcidentityskills.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Locks the permission nodes server owners have already granted.
 */
class ToolPermissionTest {

    @Test
    void everyToolNamesItsNode() {
        assertEquals("mcoriax.mcidentity.skill.tool.get_my_equipped_skills",
                new GetMyEquippedSkillsTool(new SkillToolsTest.FakePort()).getPermission());
        assertEquals("mcoriax.mcidentity.skill.tool.get_my_skill_cooldowns",
                new GetMySkillCooldownsTool(new SkillToolsTest.FakePort()).getPermission());
    }
}
