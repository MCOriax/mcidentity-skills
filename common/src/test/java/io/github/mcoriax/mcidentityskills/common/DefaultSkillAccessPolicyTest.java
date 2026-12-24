package io.github.mcoriax.mcidentityskills.common;

import io.github.mcoriax.mcidentityskills.api.ProfessionSource;
import io.github.mcoriax.mcidentityskills.api.model.SkillAccess;
import io.github.mcoriax.mcidentityskills.api.model.SkillAccessResult;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link DefaultSkillAccessPolicy}, the profession restriction that
 * decides whether a player may equip or use a skill item.
 *
 * <p>The policy is pure Java, so the whole rule is exercised here with a stubbed
 * profession source — no server, no MCIdentity, and no MythicMobs.</p>
 */
class DefaultSkillAccessPolicyTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-0000000000a1");

    /**
     * Builds a policy backed by a fixed player-to-profession mapping.
     * @param professions The active profession of each known player.
     * @return The policy under test.
     */
    private static DefaultSkillAccessPolicy policyOf(Map<UUID, String> professions) {
        ProfessionSource source = uuid -> Optional.ofNullable(professions.get(uuid));
        return new DefaultSkillAccessPolicy(source);
    }

    @Test
    @DisplayName("A matching active profession allows the skill item")
    void testMatchingProfessionAllows() {
        DefaultSkillAccessPolicy policy = policyOf(Map.of(PLAYER, "miner"));

        SkillAccessResult result = policy.evaluate(PLAYER, SkillData.of("quarry_sense", "miner"));

        assertTrue(result.isAllowed());
        assertEquals(SkillAccess.ALLOWED, result.access());
        assertEquals("miner", result.requiredProfession());
        assertEquals("miner", result.activeProfession());
    }

    @Test
    @DisplayName("Matching tolerates case and whitespace differences between the two sources")
    void testMatchingIsLenientAboutFormatting() {
        DefaultSkillAccessPolicy policy = policyOf(Map.of(PLAYER, "  MINER "));

        assertTrue(policy.evaluate(PLAYER, SkillData.of("quarry_sense", "Miner")).isAllowed());
    }

    @Test
    @DisplayName("A different active profession is denied and reports both professions")
    void testProfessionMismatchDenies() {
        DefaultSkillAccessPolicy policy = policyOf(Map.of(PLAYER, "archer"));

        SkillAccessResult result = policy.evaluate(PLAYER, SkillData.of("quarry_sense", "miner"));

        assertFalse(result.isAllowed());
        assertEquals(SkillAccess.PROFESSION_MISMATCH, result.access());
        assertEquals("miner", result.requiredProfession());
        assertEquals("archer", result.activeProfession());
    }

    @Test
    @DisplayName("A player with no worn profession is denied")
    void testNoActiveProfessionDenies() {
        DefaultSkillAccessPolicy policy = policyOf(Map.of());

        SkillAccessResult result = policy.evaluate(PLAYER, SkillData.of("quarry_sense", "miner"));

        assertFalse(result.isAllowed());
        assertEquals(SkillAccess.NO_ACTIVE_PROFESSION, result.access());
        assertEquals("miner", result.requiredProfession());
        assertTrue(result.activeProfessionOptional().isEmpty());
    }

    @Test
    @DisplayName("A blank worn profession is treated as none, never as a match")
    void testBlankActiveProfessionDenies() {
        DefaultSkillAccessPolicy policy = policyOf(Map.of(PLAYER, "   "));

        SkillAccessResult result = policy.evaluate(PLAYER, SkillData.of("quarry_sense", "miner"));

        assertFalse(result.isAllowed());
        assertEquals(SkillAccess.NO_ACTIVE_PROFESSION, result.access());
    }

    @Test
    @DisplayName("The base profession is denied every skill item it holds")
    void testBaseProfessionDenies() {
        DefaultSkillAccessPolicy policy = policyOf(Map.of(PLAYER, "player"));

        SkillAccessResult result = policy.evaluate(PLAYER, SkillData.of("quarry_sense", "miner"));

        assertFalse(result.isAllowed());
        assertEquals(SkillAccess.BASE_PROFESSION, result.access());
        assertEquals("miner", result.requiredProfession());
        assertEquals("player", result.activeProfession());
    }

    @Test
    @DisplayName("An item stamped with the base profession does not let the base profession through")
    void testBaseProfessionItemStillDenied() {
        DefaultSkillAccessPolicy policy = policyOf(Map.of(PLAYER, "player"));

        SkillAccessResult result = policy.evaluate(PLAYER, SkillData.of("quarry_sense", "player"));

        assertFalse(result.isAllowed());
        assertEquals(SkillAccess.BASE_PROFESSION, result.access());
    }

    @Test
    @DisplayName("The base profession is recognised whatever its casing and whitespace")
    void testBaseProfessionRecognisedAfterNormalization() {
        DefaultSkillAccessPolicy policy = policyOf(Map.of(PLAYER, "  PLAYER "));

        SkillAccessResult result = policy.evaluate(PLAYER, SkillData.of("quarry_sense", "miner"));

        assertFalse(result.isAllowed());
        assertEquals(SkillAccess.BASE_PROFESSION, result.access());
    }

    @Test
    @DisplayName("An unparseable skill item is denied rather than allowed through")
    void testMalformedItemDenies() {
        DefaultSkillAccessPolicy policy = policyOf(Map.of(PLAYER, "miner"));

        SkillAccessResult result = policy.evaluate(PLAYER, null);

        assertFalse(result.isAllowed());
        assertEquals(SkillAccess.MALFORMED_SKILL_ITEM, result.access());
    }

    @Test
    @DisplayName("A null player is denied without consulting the profession source")
    void testNullPlayerDenies() {
        DefaultSkillAccessPolicy policy = new DefaultSkillAccessPolicy(uuid -> {
            throw new AssertionError("the profession source must not be consulted");
        });

        SkillAccessResult result = policy.evaluate(null, SkillData.of("quarry_sense", "miner"));

        assertFalse(result.isAllowed());
        assertEquals(SkillAccess.NO_ACTIVE_PROFESSION, result.access());
    }

    @Test
    @DisplayName("A profession source that reports nothing locks every skill item")
    void testUnavailableSourceFailsClosed() {
        DefaultSkillAccessPolicy policy = new DefaultSkillAccessPolicy(uuid -> Optional.empty());

        for (String profession : new String[] {"miner", "archer", "player"}) {
            SkillAccessResult result = policy.evaluate(PLAYER, SkillData.of("some_skill", profession));
            assertFalse(result.isAllowed(), profession + " must be denied when the source is unavailable");
        }
    }

    @Test
    @DisplayName("The policy rejects a null profession source outright")
    void testNullSourceRejected() {
        assertThrows(NullPointerException.class, () -> new DefaultSkillAccessPolicy(null));
    }
}
