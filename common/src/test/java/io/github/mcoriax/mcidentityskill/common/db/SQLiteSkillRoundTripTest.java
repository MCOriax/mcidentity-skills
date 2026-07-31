package io.github.mcoriax.mcidentityskill.common.db;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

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
    @DisplayName("An identity with nothing equipped reads back empty, not missing")
    void testEmptyIdentity() {
        assertTrue(database.getEquippedSkills(IDENTITY).join().isEmpty());
    }

    @Test
    @DisplayName("An equipped skill item reads back byte for byte")
    void testRoundTrip() {
        String payload = "rO0ABXNyABpvcmcuYnVra2l0Lmludm==";
        database.setEquippedSkill(IDENTITY, 1, payload).join();

        assertEquals(payload, database.getEquippedSkills(IDENTITY).join().get(1));
    }

    @Test
    @DisplayName("Each slot is stored independently")
    void testSlotsIndependent() {
        database.setEquippedSkill(IDENTITY, 1, "first").join();
        database.setEquippedSkill(IDENTITY, 2, "second").join();

        Map<Integer, String> equipped = database.getEquippedSkills(IDENTITY).join();
        assertEquals("first", equipped.get(1));
        assertEquals("second", equipped.get(2));
        assertEquals(2, equipped.size());
    }

    @Test
    @DisplayName("The ultimate slot stores like any other")
    void testUltimateSlot() {
        database.setEquippedSkill(IDENTITY, 10, "ultimate").join();

        assertEquals("ultimate", database.getEquippedSkills(IDENTITY).join().get(10));
    }

    @Test
    @DisplayName("Two identities equip skills independently")
    void testIdentitiesIsolated() {
        database.setEquippedSkill(IDENTITY, 1, "mine").join();
        database.setEquippedSkill(OTHER_IDENTITY, 1, "theirs").join();

        assertEquals("mine", database.getEquippedSkills(IDENTITY).join().get(1));
        assertEquals("theirs", database.getEquippedSkills(OTHER_IDENTITY).join().get(1));
    }

    @Test
    @DisplayName("Clearing a slot removes only that slot")
    void testClearIsIsolated() {
        database.setEquippedSkill(IDENTITY, 1, "first").join();
        database.setEquippedSkill(IDENTITY, 2, "second").join();

        database.setEquippedSkill(IDENTITY, 1, null).join();

        Map<Integer, String> equipped = database.getEquippedSkills(IDENTITY).join();
        assertFalse(equipped.containsKey(1));
        assertEquals("second", equipped.get(2));
    }

    @Test
    @DisplayName("A full Base64 item payload survives intact")
    void testLargePayload() {
        // A serialised ItemStack with a populated data container runs to
        // kilobytes, so the column must not be a short VARCHAR.
        String payload = "A".repeat(16384);

        database.setEquippedSkill(IDENTITY, 3, payload).join();

        assertEquals(payload, database.getEquippedSkills(IDENTITY).join().get(3));
    }

    @Test
    @DisplayName("A registered skill type carries its item template")
    void testRegistryItemTemplate() {
        String item = "rO0ABXNyABpvcmcuYnVra2l0".repeat(64);

        database.createSkill("quarry_sense", "Quarry Sense", item).join();

        var types = database.getSkills().join();
        assertEquals(1, types.size());
        var type = types.iterator().next();
        assertEquals("quarry_sense", type.getSystemCode());
        assertEquals("Quarry Sense", type.getDisplayName());
        assertEquals(item, type.getItem());
    }

    @Test
    @DisplayName("A type registered without an item reads back null, not blank")
    void testRegistryItemOptional() {
        database.createSkill("dash", "Dash", null).join();

        assertNull(database.getSkills().join().iterator().next().getItem());
    }

    @Test
    @DisplayName("Registering an existing code keeps the original")
    void testRegistryIdempotent() {
        database.createSkill("dash", "Dash", null).join();
        database.createSkill("dash", "Renamed", null).join();

        var types = database.getSkills().join();
        assertEquals(1, types.size());
        assertEquals("Dash", types.iterator().next().getDisplayName());
    }

    @Test
    @DisplayName("The registry and the equipped slots are independent")
    void testRegistrySeparateFromSlots() {
        // A type existing does not equip it, and equipping does not require a
        // registered type: the slot stores the item outright.
        database.createSkill("dash", "Dash", null).join();
        assertTrue(database.getEquippedSkills(IDENTITY).join().isEmpty());

        database.setEquippedSkill(IDENTITY, 1, "unregistered-item").join();
        assertEquals(1, database.getSkills().join().size());
        assertEquals("unregistered-item", database.getEquippedSkills(IDENTITY).join().get(1));
    }
}
