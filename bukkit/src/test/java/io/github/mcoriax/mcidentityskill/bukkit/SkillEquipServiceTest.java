package io.github.mcoriax.mcidentityskill.bukkit;

import io.github.mcoriax.mcidentityskill.api.IdentitySource;
import io.github.mcoriax.mcidentityskill.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemKeys;
import io.github.mcoriax.mcidentityskill.common.MCIdentitySkillStorageProvider;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * Tests that {@link SkillEquipService} refuses the reserved base profession.
 *
 * <p>The base profession is the identity every player starts with and owns no
 * skills, so the refusal is asserted where every caller inherits it — in the
 * service rather than in the command that happens to call it today.</p>
 */
class SkillEquipServiceTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private static final UUID IDENTITY = UUID.fromString("00000000-0000-0000-0000-0000000000b2");

    /**
     * Builds a player the identity source can be asked about.
     *
     * @return The stubbed player.
     */
    private static Player player() {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(PLAYER);
        return player;
    }

    /**
     * Builds an identity source reporting one fixed identity.
     *
     * @param profession The profession code the worn identity plays.
     * @return The source under test.
     */
    private static IdentitySource wearing(String profession) {
        ActiveIdentity identity = new ActiveIdentity(IDENTITY, profession);
        return uuid -> Optional.of(identity);
    }

    @Test
    @DisplayName("The base profession cannot equip a skill, and storage is never asked")
    void testBaseProfessionCannotEquip() {
        MCIdentitySkillStorageProvider provider = mock(MCIdentitySkillStorageProvider.class);
        SkillEquipService service = new SkillEquipService(wearing("player"), provider, codec());

        SkillEquipService.EquipResult result =
                service.equip(player(), 1, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.BASE_PROFESSION, result);
        verifyNoInteractions(provider);
    }

    @Test
    @DisplayName("The base profession is refused whatever casing MCIdentity reports it in")
    void testBaseProfessionRefusedAfterNormalization() {
        MCIdentitySkillStorageProvider provider = mock(MCIdentitySkillStorageProvider.class);
        SkillEquipService service = new SkillEquipService(wearing("  PLAYER "), provider, codec());

        SkillEquipService.EquipResult result =
                service.equip(player(), 1, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.BASE_PROFESSION, result);
        verifyNoInteractions(provider);
    }

    @Test
    @DisplayName("An out of range slot is still refused before the identity is read")
    void testInvalidSlotRefusedFirst() {
        MCIdentitySkillStorageProvider provider = mock(MCIdentitySkillStorageProvider.class);
        SkillEquipService service = new SkillEquipService(uuid -> {
            throw new AssertionError("the identity source must not be consulted");
        }, provider, codec());

        SkillEquipService.EquipResult result =
                service.equip(player(), 0, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.INVALID_SLOT, result);
        verifyNoInteractions(provider);
    }

    @Test
    @DisplayName("A player wearing no identity is refused before storage is touched")
    void testNoIdentityRefused() {
        MCIdentitySkillStorageProvider provider = mock(MCIdentitySkillStorageProvider.class);
        SkillEquipService service = new SkillEquipService(uuid -> Optional.empty(), provider, codec());

        SkillEquipService.EquipResult result =
                service.equip(player(), 1, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.NO_IDENTITY, result);
        verifyNoInteractions(provider);
    }

    /**
     * A codec over this plugin's real key names.
     *
     * @return The codec under test.
     */
    private static SkillItemCodec codec() {
        Plugin plugin = mock(Plugin.class);
        when(plugin.getName()).thenReturn("MCIdentitySkill");
        return new SkillItemCodec(new SkillItemKeys(plugin));
    }

    /**
     * An item whose persistent data container is a plain map.
     *
     * <p>The codec's contract is with the container interface, so no server is
     * needed to give an item a skill code to be read back.</p>
     *
     * @param skillCode The code to store, or null for an item carrying none.
     * @return The stubbed item.
     */
    private static ItemStack itemWithCode(String skillCode) {
        Map<NamespacedKey, Object> backing = new HashMap<>();
        Plugin plugin = mock(Plugin.class);
        when(plugin.getName()).thenReturn("MCIdentitySkill");
        SkillItemKeys keys = new SkillItemKeys(plugin);
        if (skillCode != null) {
            backing.put(keys.skillCode(), skillCode);
            backing.put(keys.profession(), "miner");
        }

        PersistentDataContainer container = mock(PersistentDataContainer.class);
        when(container.has(any(NamespacedKey.class), any())).thenAnswer(
                invocation -> backing.containsKey(invocation.getArgument(0, NamespacedKey.class)));
        when(container.get(any(NamespacedKey.class), eq(PersistentDataType.STRING))).thenAnswer(
                invocation -> backing.get(invocation.getArgument(0, NamespacedKey.class)));
        when(container.get(any(NamespacedKey.class), eq(PersistentDataType.INTEGER))).thenAnswer(
                invocation -> backing.get(invocation.getArgument(0, NamespacedKey.class)));

        ItemMeta meta = mock(ItemMeta.class);
        when(meta.getPersistentDataContainer()).thenReturn(container);

        ItemStack item = mock(ItemStack.class);
        when(item.getItemMeta()).thenReturn(meta);
        return item;
    }

    @Test
    @DisplayName("An item carrying no skill code is refused before storage is touched")
    void testItemWithoutCodeRefused() {
        MCIdentitySkillStorageProvider provider = mock(MCIdentitySkillStorageProvider.class);
        SkillEquipService service = new SkillEquipService(wearing("miner"), provider, codec());

        SkillEquipService.EquipResult result =
                service.equip(player(), 1, itemWithCode(null)).join();

        assertEquals(SkillEquipService.EquipResult.UNREADABLE_ITEM, result);
        verifyNoInteractions(provider);
    }

    @Test
    @DisplayName("A slot holding the same skill matches whatever casing either side was typed in")
    void testSameSkillMatchesAcrossCasing() {
        SkillEquipService service = new SkillEquipService(
                wearing("miner"), mock(MCIdentitySkillStorageProvider.class), codec());

        assertTrue(service.matchesSkillCode(itemWithCode("Quarry_Sense"), "quarry_sense"));
        assertTrue(service.matchesSkillCode(itemWithCode("  QUARRY_SENSE  "), "quarry_sense"));
    }

    @Test
    @DisplayName("A slot holding a different skill, or no skill at all, does not match")
    void testDifferentSkillDoesNotMatch() {
        SkillEquipService service = new SkillEquipService(
                wearing("miner"), mock(MCIdentitySkillStorageProvider.class), codec());

        assertFalse(service.matchesSkillCode(itemWithCode("tunnel_vision"), "quarry_sense"));
        assertFalse(service.matchesSkillCode(itemWithCode(null), "quarry_sense"));
        assertFalse(service.matchesSkillCode(null, "quarry_sense"));
    }
}
