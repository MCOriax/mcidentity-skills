package io.github.mcoriax.mcidentityskills.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Locks the {@link SkillKeys} names: items in player inventories already carry them.
 */
class SkillKeysTest {

    @Test
    @DisplayName("The stored key names never change")
    void testKeyNames() {
        assertEquals("skill_code", SkillKeys.SKILL_CODE);
        assertEquals("profession", SkillKeys.PROFESSION);
        assertEquals("display_name", SkillKeys.DISPLAY_NAME);
        assertEquals("skill_skin", SkillKeys.SKILL_SKIN);
        assertEquals("cooldown_seconds", SkillKeys.COOLDOWN_SECONDS);
    }
}
