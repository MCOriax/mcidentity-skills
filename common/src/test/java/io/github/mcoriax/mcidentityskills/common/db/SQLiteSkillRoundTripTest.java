package io.github.mcoriax.mcidentityskills.common.db;

import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Round trip tests for the SQLite backend against a real database file.
 *
 * <p>SQLite needs no external service, so the default backend is exercised for
 * real rather than over mocks. The other SQL dialects share every query with it
 * through the abstract base, so a bug in the shared logic shows up here.</p>
 */
class SQLiteSkillRoundTripTest {

    private static final UUID IDENTITY = UUID.fromString("00000000-0000-0000-0000-0000000000e1");
    private static final UUID OTHER_IDENTITY = UUID.fromString("00000000-0000-0000-0000-0000000000e2");

    private SQLiteDB database;

    @BeforeEach
    void setUp(@TempDir Path tempDir) {
        database = new SQLiteDB(tempDir.resolve("skills.db").toString());
        database.initializeSchema().join();
    }

    @Test
    @DisplayName("Re-running the schema is harmless")
    void testSchemaIdempotent() {
        assertDoesNotThrow(() -> database.initializeSchema().join());
    }

    @Test
    @DisplayName("A player with nothing equipped reads back empty, not missing")
    void testEmptyIdentity() {
        assertTrue(database.getEquippedSkills(IDENTITY).join().isEmpty());
    }

    @Test
    @DisplayName("An equipped skill item reads back byte for byte")
    void testRoundTrip() {
        String payload = "rO0ABXNyABpvcmcuYnVra2l0Lmludm==";
        database.equipSkill(IDENTITY, 1, "code1", payload).join();

        assertEquals(payload, database.getEquippedSkills(IDENTITY).join().get(1));
    }

    @Test
    @DisplayName("Each slot is stored independently")
    void testSlotsIndependent() {
        database.equipSkill(IDENTITY, 1, "code2", "first").join();
        database.equipSkill(IDENTITY, 2, "code3", "second").join();

        Map<Integer, String> equipped = database.getEquippedSkills(IDENTITY).join();
        assertEquals("first", equipped.get(1));
        assertEquals("second", equipped.get(2));
        assertEquals(2, equipped.size());
    }

    @Test
    @DisplayName("The ultimate slot stores like any other")
    void testUltimateSlot() {
        database.equipSkill(IDENTITY, 10, "code4", "ultimate").join();

        assertEquals("ultimate", database.getEquippedSkills(IDENTITY).join().get(10));
    }

    @Test
    @DisplayName("Two players equip skills independently")
    void testIdentitiesIsolated() {
        database.equipSkill(IDENTITY, 1, "code5", "mine").join();
        database.equipSkill(OTHER_IDENTITY, 1, "code6", "theirs").join();

        assertEquals("mine", database.getEquippedSkills(IDENTITY).join().get(1));
        assertEquals("theirs", database.getEquippedSkills(OTHER_IDENTITY).join().get(1));
    }

    @Test
    @DisplayName("A filled slot keeps its item")
    void testFilledSlotIsNeverReplaced() {
        assertEquals(EquipResult.EQUIPPED, database.equipSkill(IDENTITY, 1, "code7", "first").join());
        assertEquals(EquipResult.SLOT_OCCUPIED, database.equipSkill(IDENTITY, 1, "code8", "second").join());

        assertEquals("first", database.getEquippedSkills(IDENTITY).join().get(1));
    }

    @Test
    @DisplayName("The database refuses the same skill in another slot of the same player only")
    void testSkillIsHeldOnce() {
        database.equipSkill(IDENTITY, 1, "dash", "first").join();

        assertEquals(EquipResult.DUPLICATE_SKILL, database.equipSkill(IDENTITY, 2, "dash", "second").join());
        assertEquals(Map.of(1, "first"), database.getEquippedSkills(IDENTITY).join());
        assertEquals(EquipResult.EQUIPPED, database.equipSkill(OTHER_IDENTITY, 2, "dash", "theirs").join());
    }

    @Test
    @DisplayName("A failed read or write reaches the caller instead of looking like an answer")
    void testFailureReachesTheCaller(@TempDir Path tempDir) {
        SQLiteDB unreachable = new SQLiteDB(tempDir.resolve("missing/skills.db").toString());

        assertThrows(CompletionException.class, () -> unreachable.getEquippedSkills(IDENTITY).join());
        assertThrows(CompletionException.class, () -> unreachable.equipSkill(IDENTITY, 1, "code9", "item").join());
    }

    @Test
    @DisplayName("A full Base64 item payload survives intact")
    void testLargePayload() {
        // A serialised ItemStack with a populated data container runs to
        // kilobytes, so the column must not be a short VARCHAR.
        String payload = "A".repeat(16384);

        database.equipSkill(IDENTITY, 3, "code10", payload).join();

        assertEquals(payload, database.getEquippedSkills(IDENTITY).join().get(3));
    }
}
