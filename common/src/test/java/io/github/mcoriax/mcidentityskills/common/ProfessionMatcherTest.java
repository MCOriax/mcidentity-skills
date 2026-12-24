package io.github.mcoriax.mcidentityskills.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link ProfessionMatcher}, the comparison behind the plugin's
 * central restriction.
 */
class ProfessionMatcherTest {

    @Test
    @DisplayName("Matching ignores case and surrounding whitespace")
    void testLenientFormatting() {
        assertTrue(ProfessionMatcher.matches("miner", "miner"));
        assertTrue(ProfessionMatcher.matches("Miner", "miner"));
        assertTrue(ProfessionMatcher.matches("miner", "MINER"));
        assertTrue(ProfessionMatcher.matches("  miner  ", "miner"));
    }

    @Test
    @DisplayName("Matching is otherwise exact, with no wildcard or prefix match")
    void testExactMatch() {
        assertFalse(ProfessionMatcher.matches("miner", "archer"));
        assertFalse(ProfessionMatcher.matches("miner", "mine"));
        assertFalse(ProfessionMatcher.matches("miner", "miners"));
        assertFalse(ProfessionMatcher.matches("*", "miner"));
        assertFalse(ProfessionMatcher.matches("any", "miner"));
    }

    @Test
    @DisplayName("A missing or blank requirement matches nothing")
    void testBlankRequirementNeverMatches() {
        assertFalse(ProfessionMatcher.matches(null, "miner"));
        assertFalse(ProfessionMatcher.matches("", "miner"));
        assertFalse(ProfessionMatcher.matches("   ", "miner"));
        assertFalse(ProfessionMatcher.matches(null, null));
    }

    @Test
    @DisplayName("A missing or blank active profession matches nothing")
    void testBlankActiveNeverMatches() {
        assertFalse(ProfessionMatcher.matches("miner", null));
        assertFalse(ProfessionMatcher.matches("miner", ""));
        assertFalse(ProfessionMatcher.matches("miner", "   "));
    }

    @Test
    @DisplayName("Normalizing trims, lower-cases, and drops blanks")
    void testNormalize() {
        assertEquals("miner", ProfessionMatcher.normalize("  MiNeR "));
        assertNull(ProfessionMatcher.normalize(null));
        assertNull(ProfessionMatcher.normalize(""));
        assertNull(ProfessionMatcher.normalize("  "));
    }
}
