package io.github.mcoriax.mcidentityskills.bukkit.gui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link SkillGuiLayout}.
 *
 * <p>The layout maps between an inventory position and a stored slot number.
 * Getting one direction wrong while the other stays right would silently equip
 * skills into the wrong slot, and because an equipped skill is permanent that
 * mistake could not be undone — so the round trip is asserted both ways.</p>
 */
class SkillGuiLayoutTest {

    @Test
    @DisplayName("Every skill slot maps to an inventory slot and back unchanged")
    void testRoundTrip() {
        for (int skillSlot = 1; skillSlot <= SkillGuiLayout.slotCount(); skillSlot++) {
            int inventorySlot = SkillGuiLayout.inventorySlot(skillSlot);
            assertEquals(skillSlot, SkillGuiLayout.skillSlot(inventorySlot),
                    "skill slot " + skillSlot + " did not round trip");
        }
    }

    @Test
    @DisplayName("No two skill slots share an inventory position")
    void testPositionsUnique() {
        Set<Integer> seen = new HashSet<>();
        for (int skillSlot = 1; skillSlot <= SkillGuiLayout.slotCount(); skillSlot++) {
            assertTrue(seen.add(SkillGuiLayout.inventorySlot(skillSlot)),
                    "duplicate inventory slot for skill slot " + skillSlot);
        }
    }

    @Test
    @DisplayName("Positions stay inside the menu and clear of the close button")
    void testPositionsWithinMenu() {
        for (int skillSlot = 1; skillSlot <= SkillGuiLayout.slotCount(); skillSlot++) {
            int inventorySlot = SkillGuiLayout.inventorySlot(skillSlot);
            assertTrue(inventorySlot >= 0 && inventorySlot < SkillGuiLayout.SIZE,
                    "slot " + skillSlot + " falls outside the menu");
            assertNotEquals(SkillGuiLayout.CLOSE_SLOT, inventorySlot,
                    "slot " + skillSlot + " collides with the close button");
        }
    }

    @Test
    @DisplayName("A position holding no skill slot reports zero")
    void testUnmappedPosition() {
        assertEquals(0, SkillGuiLayout.skillSlot(SkillGuiLayout.CLOSE_SLOT));
        assertEquals(0, SkillGuiLayout.skillSlot(0));
    }

    @Test
    @DisplayName("Slot numbers outside the range are rejected")
    void testOutOfRange() {
        assertThrows(IllegalArgumentException.class, () -> SkillGuiLayout.inventorySlot(0));
        assertThrows(IllegalArgumentException.class,
                () -> SkillGuiLayout.inventorySlot(SkillGuiLayout.slotCount() + 1));
        assertFalse(SkillGuiLayout.isValidSlot(0));
        assertFalse(SkillGuiLayout.isValidSlot(SkillGuiLayout.slotCount() + 1));
        assertTrue(SkillGuiLayout.isValidSlot(SkillGuiLayout.ULTIMATE_SLOT));
    }

    @Test
    @DisplayName("The layout matches MCIdentityRune's, which it deliberately mirrors")
    void testMirrorsRuneLayout() {
        // Hard-coded rather than derived, so a change to either menu shows up
        // here instead of the two silently drifting apart.
        int[] expected = {10, 12, 14, 16, 29, 31, 33, 48, 50, 53};
        assertEquals(expected.length, SkillGuiLayout.slotCount());
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], SkillGuiLayout.inventorySlot(i + 1));
        }
        assertEquals(54, SkillGuiLayout.SIZE);
        assertEquals(45, SkillGuiLayout.CLOSE_SLOT);
    }
}
