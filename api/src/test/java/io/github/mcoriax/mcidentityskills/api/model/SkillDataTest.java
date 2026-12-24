package io.github.mcoriax.mcidentityskills.api.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link SkillData}, the record describing what a skill item stores.
 *
 * <p>Item data can be authored by anyone with NBT access, so the guarantees
 * asserted here are what let the rest of the plugin trust a constructed
 * instance.</p>
 */
class SkillDataTest {

    @Test
    @DisplayName("Required values are trimmed and kept")
    void testRequiredValues() {
        SkillData skill = new SkillData("  quarry_sense ", " miner ", null, null, 0);

        assertEquals("quarry_sense", skill.skillCode());
        assertEquals("miner", skill.profession());
    }

    @Test
    @DisplayName("A missing skill code or profession is rejected outright")
    void testRequiredValuesEnforced() {
        assertThrows(IllegalArgumentException.class, () -> SkillData.of(null, "miner"));
        assertThrows(IllegalArgumentException.class, () -> SkillData.of("", "miner"));
        assertThrows(IllegalArgumentException.class, () -> SkillData.of("   ", "miner"));
        assertThrows(IllegalArgumentException.class, () -> SkillData.of("quarry_sense", null));
        assertThrows(IllegalArgumentException.class, () -> SkillData.of("quarry_sense", ""));
        assertThrows(IllegalArgumentException.class, () -> SkillData.of("quarry_sense", "   "));
    }

    @Test
    @DisplayName("Over-long required values are rejected")
    void testRequiredValueLengthBounded() {
        String tooLong = "a".repeat(SkillData.MAX_VALUE_LENGTH + 1);

        assertThrows(IllegalArgumentException.class, () -> SkillData.of(tooLong, "miner"));
        assertThrows(IllegalArgumentException.class, () -> SkillData.of("quarry_sense", tooLong));
    }

    @Test
    @DisplayName("Blank and over-long optional values become absent")
    void testOptionalValuesNormalized() {
        String tooLong = "a".repeat(SkillData.MAX_VALUE_LENGTH + 1);
        SkillData skill = new SkillData("quarry_sense", "miner", "   ", tooLong, 0);

        assertNull(skill.displayName());
        assertNull(skill.skillSkin());
        assertEquals("quarry_sense", skill.displayNameOrCode());
        assertEquals(SkillData.DEFAULT_SKIN_ID, skill.skillSkinOrDefault());
    }

    @Test
    @DisplayName("Present optional values are trimmed and used")
    void testOptionalValuesKept() {
        SkillData skill = new SkillData("quarry_sense", "miner", " Quarry Sense ", " ore_glow ", 0);

        assertEquals("Quarry Sense", skill.displayNameOrCode());
        assertEquals("ore_glow", skill.skillSkinOrDefault());
    }

    @Test
    @DisplayName("The cooldown is clamped into range")
    void testCooldownClamped() {
        assertEquals(0, new SkillData("s", "miner", null, null, -30).cooldownSeconds());
        assertEquals(45, new SkillData("s", "miner", null, null, 45).cooldownSeconds());
        assertEquals(SkillData.MAX_COOLDOWN_SECONDS,
                new SkillData("s", "miner", null, null, Integer.MAX_VALUE).cooldownSeconds());
    }

    @Test
    @DisplayName("Only a positive cooldown counts as a local re-use guard")
    void testHasCooldown() {
        assertFalse(SkillData.of("quarry_sense", "miner").hasCooldown());
        assertTrue(new SkillData("quarry_sense", "miner", null, null, 1).hasCooldown());
    }
}
