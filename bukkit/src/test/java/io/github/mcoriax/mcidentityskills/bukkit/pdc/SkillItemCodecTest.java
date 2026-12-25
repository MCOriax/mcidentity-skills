package io.github.mcoriax.mcidentityskills.bukkit.pdc;

import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import io.github.mcoriax.mcidentityskills.common.SkillItemSeal;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Round trip and defensive-read tests for {@link SkillItemCodec}, the plugin's
 * entire storage layer.
 *
 * <p>Booting a server to get a real {@code ItemStack} is unnecessary: the codec's
 * contract is with the {@link PersistentDataContainer} interface, so the
 * container is backed by a plain map here and the round trip is exercised
 * directly.</p>
 */
class SkillItemCodecTest {

    private SkillItemKeys keys;
    private SkillItemCodec codec;
    private Map<NamespacedKey, Object> stored;
    private ItemStack item;

    @BeforeEach
    void setUp() {
        keys = new SkillItemKeys();
        codec = new SkillItemCodec(keys, new SkillItemSeal("k".repeat(32)));
        stored = new HashMap<>();
        item = itemBackedBy(stored);
    }

    @Test
    @DisplayName("Written skill data reads back unchanged")
    void testRoundTrip() {
        SkillData written = new SkillData("quarry_sense", "miner", "Quarry Sense", "ore_glow", 45);

        assertTrue(codec.write(item, written));
        assertTrue(codec.isSkillItem(item));

        SkillData read = codec.read(item).orElseThrow();
        assertEquals(written, read);
    }

    @Test
    @DisplayName("The profession is normalized on write so a mis-cased item still matches")
    void testProfessionNormalizedOnWrite() {
        codec.write(item, SkillData.of("quarry_sense", "MiNeR"));

        assertEquals("miner", stored.get(keys.profession()));
    }

    @Test
    @DisplayName("Absent optional values are removed rather than left stale")
    void testOptionalValuesRemoved() {
        codec.write(item, new SkillData("quarry_sense", "miner", "Quarry Sense", "ore_glow", 45));
        codec.write(item, SkillData.of("quarry_sense", "miner"));

        assertFalse(stored.containsKey(keys.displayName()));
        assertFalse(stored.containsKey(keys.skillSkin()));
        assertFalse(stored.containsKey(keys.cooldownSeconds()));

        SkillData read = codec.read(item).orElseThrow();
        assertNull(read.displayName());
        assertEquals(0, read.cooldownSeconds());
    }

    @Test
    @DisplayName("An ordinary item is not a skill item and reads as empty")
    void testOrdinaryItem() {
        assertFalse(codec.isSkillItem(item));
        assertEquals(Optional.empty(), codec.read(item));
    }

    @Test
    @DisplayName("An item claiming to be a skill but missing its profession is malformed")
    void testMissingProfessionIsMalformed() {
        stored.put(keys.skillCode(), "quarry_sense");

        // Still recognised as ours, so the action is denied rather than ignored.
        assertTrue(codec.isSkillItem(item));
        assertEquals(Optional.empty(), codec.read(item));
    }

    @Test
    @DisplayName("An item missing its skill code is malformed")
    void testMissingSkillCodeIsMalformed() {
        stored.put(keys.profession(), "miner");

        assertTrue(codec.isSkillItem(item));
        assertEquals(Optional.empty(), codec.read(item));
    }

    @Test
    @DisplayName("Blank stored values are malformed, never treated as permissive")
    void testBlankValuesAreMalformed() {
        stored.put(keys.skillCode(), "quarry_sense");
        stored.put(keys.profession(), "   ");

        assertEquals(Optional.empty(), codec.read(item));
    }

    @Test
    @DisplayName("A crafted over-long value is rejected instead of partially honoured")
    void testOverlongValueRejected() {
        stored.put(keys.skillCode(), "a".repeat(SkillData.MAX_VALUE_LENGTH + 1));
        stored.put(keys.profession(), "miner");

        assertEquals(Optional.empty(), codec.read(item));
    }

    @Test
    @DisplayName("An item whose values were written by a client is not a usable skill")
    void testUnsealedItemRejected() {
        codec.write(item, new SkillData("quarry_sense", "miner", null, null, 45));
        stored.remove(keys.cooldownSeconds());
        assertEquals(Optional.empty(), codec.read(item), "a changed value breaks the seal");

        codec.write(item, SkillData.of("quarry_sense", "miner"));
        stored.remove(keys.seal());
        assertTrue(codec.isSkillItem(item));
        assertEquals(Optional.empty(), codec.read(item), "an item without a seal");
    }

    @Test
    @DisplayName("Clearing turns a skill item back into an ordinary item")
    void testClear() {
        codec.write(item, new SkillData("quarry_sense", "miner", "Quarry Sense", "ore_glow", 45));

        assertTrue(codec.clear(item));
        assertFalse(codec.isSkillItem(item));
        assertTrue(stored.isEmpty());
    }

    @Test
    @DisplayName("A null item is neither a skill item nor readable")
    void testNullItem() {
        assertFalse(codec.isSkillItem(null));
        assertEquals(Optional.empty(), codec.read(null));
        assertFalse(codec.write(null, SkillData.of("quarry_sense", "miner")));
        assertFalse(codec.clear(null));
    }

    /**
     * Builds an item whose persistent data container is backed by the given map.
     * @param backing The map holding the stored values.
     * @return The mocked item.
     */
    private static ItemStack itemBackedBy(Map<NamespacedKey, Object> backing) {
        PersistentDataContainer container = mock(PersistentDataContainer.class);

        when(container.has(any(NamespacedKey.class), any())).thenAnswer(
                invocation -> backing.containsKey(invocation.getArgument(0, NamespacedKey.class)));
        when(container.get(any(NamespacedKey.class), eq(PersistentDataType.STRING))).thenAnswer(
                invocation -> backing.get(invocation.getArgument(0, NamespacedKey.class)));
        when(container.get(any(NamespacedKey.class), eq(PersistentDataType.INTEGER))).thenAnswer(
                invocation -> backing.get(invocation.getArgument(0, NamespacedKey.class)));
        doAnswer(invocation -> backing.put(
                invocation.getArgument(0, NamespacedKey.class), invocation.getArgument(2)))
                .when(container).set(any(NamespacedKey.class), any(), any());
        doAnswer(invocation -> backing.remove(invocation.getArgument(0, NamespacedKey.class)))
                .when(container).remove(any(NamespacedKey.class));

        ItemMeta meta = mock(ItemMeta.class);
        when(meta.getPersistentDataContainer()).thenReturn(container);

        ItemStack item = mock(ItemStack.class);
        when(item.getItemMeta()).thenReturn(meta);
        return item;
    }

    @Test
    @DisplayName("The keys keep the namespace existing skill items carry, whatever the plugin is called")
    void testKeysAreNamespaced() {
        for (NamespacedKey key : new NamespacedKey[] {keys.skillCode(), keys.profession(),
                keys.displayName(), keys.skillSkin(), keys.cooldownSeconds(), keys.seal()}) {
            assertEquals("mcidentityskill", key.getNamespace());
            assertTrue(Set.of("skill_code", "profession", "display_name", "skill_skin", "cooldown_seconds", "seal")
                    .contains(key.getKey()), key.getKey() + " should be a documented key");
        }
    }
}
