package io.github.mcoriax.mcidentityskill.bukkit;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskill.api.ProfessionSource;
import io.github.mcoriax.mcidentityskill.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemKeys;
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
 * <p>The base profession is the player every player starts with and owns no
 * skills, so the refusal is asserted where every caller inherits it — in the
 * service rather than in the command that happens to call it today.</p>
 */
class SkillEquipServiceTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private static final UUID PLAYER_UUID = UUID.fromString("00000000-0000-0000-0000-0000000000b2");

    /**
     * Builds a player the player source can be asked about.
     *
     * @return The stubbed player.
     */
    private static Player player() {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(PLAYER);
        return player;
    }

    /**
     * Builds a profession source reporting one fixed worn profession.
     *
     * @param profession The profession code the worn profession plays.
     * @return The source under test.
     */
    private static ProfessionSource wearing(String profession) {
        return uuid -> Optional.of(profession);
    }

    @Test
    @DisplayName("The base profession cannot equip a skill, and storage is never asked")
    void testBaseProfessionCannotEquip() {
        IMCIdentitySkillDB storage = mock(IMCIdentitySkillDB.class);
        SkillEquipService service = new SkillEquipService(wearing("player"), storage, codec(), mock(PlatformScheduler.class));

        SkillEquipService.EquipResult result =
                service.equip(player(), 1, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.BASE_PROFESSION, result);
        verifyNoInteractions(storage);
    }

    @Test
    @DisplayName("The base profession is refused whatever casing MCIdentity reports it in")
    void testBaseProfessionRefusedAfterNormalization() {
        IMCIdentitySkillDB storage = mock(IMCIdentitySkillDB.class);
        SkillEquipService service = new SkillEquipService(wearing("  PLAYER "), storage, codec(), mock(PlatformScheduler.class));

        SkillEquipService.EquipResult result =
                service.equip(player(), 1, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.BASE_PROFESSION, result);
        verifyNoInteractions(storage);
    }

    @Test
    @DisplayName("An out of range slot is still refused before the profession is read")
    void testInvalidSlotRefusedFirst() {
        IMCIdentitySkillDB storage = mock(IMCIdentitySkillDB.class);
        SkillEquipService service = new SkillEquipService(uuid -> {
            throw new AssertionError("the profession source must not be consulted");
        }, storage, codec(), mock(PlatformScheduler.class));

        SkillEquipService.EquipResult result =
                service.equip(player(), 0, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.INVALID_SLOT, result);
        verifyNoInteractions(storage);
    }

    @Test
    @DisplayName("A player wearing no profession is refused before storage is touched")
    void testNoIdentityRefused() {
        IMCIdentitySkillDB storage = mock(IMCIdentitySkillDB.class);
        SkillEquipService service = new SkillEquipService(uuid -> Optional.empty(), storage, codec(), mock(PlatformScheduler.class));

        SkillEquipService.EquipResult result =
                service.equip(player(), 1, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.NO_PROFESSION, result);
        verifyNoInteractions(storage);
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
        IMCIdentitySkillDB storage = mock(IMCIdentitySkillDB.class);
        SkillEquipService service = new SkillEquipService(wearing("miner"), storage, codec(), mock(PlatformScheduler.class));

        SkillEquipService.EquipResult result =
                service.equip(player(), 1, itemWithCode(null)).join();

        assertEquals(SkillEquipService.EquipResult.UNREADABLE_ITEM, result);
        verifyNoInteractions(storage);
    }

    @Test
    @DisplayName("A slot holding the same skill matches whatever casing either side was typed in")
    void testSameSkillMatchesAcrossCasing() {
        EquippedSkillCodes codes = new EquippedSkillCodes(codec(), mock(PlatformScheduler.class));

        assertTrue(codes.matches(itemWithCode("Quarry_Sense"), "quarry_sense"));
        assertTrue(codes.matches(itemWithCode("  QUARRY_SENSE  "), "quarry_sense"));
    }

    @Test
    @DisplayName("A slot holding a different skill, or no skill at all, does not match")
    void testDifferentSkillDoesNotMatch() {
        EquippedSkillCodes codes = new EquippedSkillCodes(codec(), mock(PlatformScheduler.class));

        assertFalse(codes.matches(itemWithCode("tunnel_vision"), "quarry_sense"));
        assertFalse(codes.matches(itemWithCode(null), "quarry_sense"));
        assertFalse(codes.matches(null, "quarry_sense"));
    }
}
