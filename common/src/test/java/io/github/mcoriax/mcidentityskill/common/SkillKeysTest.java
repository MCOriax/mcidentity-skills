package io.github.mcoriax.mcidentityskill.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the {@link SkillKeys} allow-list of persistent data container key
 * names.
 */
class SkillKeysTest {

    @Test
    @DisplayName("Every documented key is accepted")
    void testValidKeys() {
        for (String key : new String[] {"skill_code", "profession", "display_name",
                "skill_skin", "cooldown_seconds"}) {
            assertTrue(SkillKeys.isValid(key), key + " should be valid");
        }
    }

    @Test
    @DisplayName("Null, unknown and tampered key names are rejected")
    void testInvalidKeys() {
        assertFalse(SkillKeys.isValid(null));
        assertFalse(SkillKeys.isValid(""));
        assertFalse(SkillKeys.isValid("ability_code"));
        assertFalse(SkillKeys.isValid("profession "));
        assertFalse(SkillKeys.isValid("mcidentityskill:profession"));
    }

    @Test
    @DisplayName("Validation is case-sensitive to match the stored key names")
    void testCaseSensitive() {
        assertFalse(SkillKeys.isValid("PROFESSION"));
        assertFalse(SkillKeys.isValid("Skill_Code"));
    }

    @Test
    @DisplayName("Only the skill code and profession are mandatory")
    void testRequiredKeys() {
        assertTrue(SkillKeys.isRequired(SkillKeys.SKILL_CODE));
        assertTrue(SkillKeys.isRequired(SkillKeys.PROFESSION));
        assertFalse(SkillKeys.isRequired(SkillKeys.DISPLAY_NAME));
        assertFalse(SkillKeys.isRequired(SkillKeys.SKILL_SKIN));
        assertFalse(SkillKeys.isRequired(SkillKeys.COOLDOWN_SECONDS));
        assertFalse(SkillKeys.isRequired(null));
    }

    @Test
    @DisplayName("Every required key is also a recognised key")
    void testRequiredKeysAreValid() {
        assertTrue(SkillKeys.ALL.containsAll(SkillKeys.REQUIRED));
    }
}
