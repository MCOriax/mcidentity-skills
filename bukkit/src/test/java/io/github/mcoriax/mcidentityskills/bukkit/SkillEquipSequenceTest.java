package io.github.mcoriax.mcidentityskills.bukkit;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests what happens to the skill item around the storage calls of an equip: it is
 * stored once, or the player has it back.
 */
class SkillEquipSequenceTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-0000000000a1");

    private final IMCIdentitySkillDB storage = mock(IMCIdentitySkillDB.class);
    private final PlatformScheduler scheduler = mock(PlatformScheduler.class);
    private final Player player = mock(Player.class);
    private final PlayerInventory inventory = mock(PlayerInventory.class);
    private final CompletableFuture<Map<Integer, String>> slots = new CompletableFuture<>();
    private ItemStack held;
    private ItemStack offered;

    @BeforeEach
    void setUp() {
        held = SkillEquipServiceTest.itemWithCode("quarry_sense");
        offered = SkillEquipServiceTest.itemWithCode("quarry_sense");
        when(held.clone()).thenReturn(offered);
        when(held.getAmount()).thenReturn(1);
        when(offered.isSimilar(held)).thenReturn(true);
        when(player.getUniqueId()).thenReturn(PLAYER);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.getItemInMainHand()).thenReturn(held);
        when(inventory.addItem(any(ItemStack.class))).thenReturn(new HashMap<>());
        when(storage.getEquippedSkills(PLAYER)).thenReturn(slots);
        when(storage.equipSkill(any(), anyInt(), any(), any())).thenReturn(CompletableFuture.completedFuture(EquipResult.EQUIPPED));
        doAnswer(call -> {
            call.getArgument(1, Runnable.class).run();
            return null;
        }).when(scheduler).runForEntity(any(), any(), any());
    }

    private CompletableFuture<EquipResult> equip(int slot) {
        return service("miner").equip(player, slot, held);
    }

    private SkillEquipService service(String worn) {
        return new SkillEquipService(uuid -> Optional.of(worn), storage, SkillEquipServiceTest.codec(), scheduler);
    }

    @Test
    @DisplayName("Two equips at once store one skill, and the next equip works again")
    void testTwoEquipsAtOnce() {
        SkillEquipService service = service("miner");
        CompletableFuture<EquipResult> first = service.equip(player, 1, held);
        CompletableFuture<EquipResult> second = service.equip(player, 2, held);
        slots.complete(Map.of());

        assertEquals(EquipResult.BUSY, second.join());
        assertEquals(EquipResult.EQUIPPED, first.join());
        verify(storage, times(1)).equipSkill(any(), anyInt(), any(), any());
        verify(held, times(1)).setAmount(0);
        assertEquals(EquipResult.EQUIPPED, service.equip(player, 2, held).join());
    }

    @Test
    @DisplayName("A failed write gives the item back")
    void testFailedWriteGivesTheItemBack() {
        when(storage.equipSkill(any(), anyInt(), any(), any()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("down")));
        slots.complete(Map.of());

        assertEquals(EquipResult.STORAGE_FAILED, equip(1).join());
        verify(held).setAmount(0);
        verify(inventory).addItem(offered);
    }

    @Test
    @DisplayName("A write that happened although its answer was lost does not give the item back")
    void testLostAnswer() {
        Map<Integer, String> stored = new HashMap<>();
        when(storage.getEquippedSkills(PLAYER)).thenReturn(CompletableFuture.completedFuture(stored));
        when(storage.equipSkill(any(), anyInt(), any(), any())).thenAnswer(call -> {
            stored.put(call.getArgument(1), call.getArgument(3));
            return CompletableFuture.failedFuture(new IllegalStateException("timeout"));
        });

        assertEquals(EquipResult.EQUIPPED, equip(1).join());
        verify(inventory, never()).addItem(any(ItemStack.class));
    }

    @Test
    @DisplayName("When nobody can tell whether the write happened, the item is not given back")
    void testUnclearWrite() {
        when(storage.getEquippedSkills(PLAYER)).thenReturn(slots,
                CompletableFuture.failedFuture(new IllegalStateException("down")));
        when(storage.equipSkill(any(), anyInt(), any(), any()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("timeout")));
        slots.complete(Map.of());

        assertEquals(EquipResult.STORAGE_UNCLEAR, equip(1).join());
        verify(inventory, never()).addItem(any(ItemStack.class));
    }

    @Test
    @DisplayName("A slot another server filled meanwhile gives the item back")
    void testSlotFilledMeanwhileGivesTheItemBack() {
        when(storage.equipSkill(eq(PLAYER), eq(1), eq("quarry_sense"), any())).thenReturn(CompletableFuture.completedFuture(EquipResult.SLOT_OCCUPIED));
        slots.complete(Map.of());

        assertEquals(EquipResult.SLOT_OCCUPIED, equip(1).join());
        verify(inventory).addItem(offered);
    }

    @Test
    @DisplayName("A failed read stores nothing and leaves the item in the hand")
    void testFailedReadLeavesTheItem() {
        slots.completeExceptionally(new IllegalStateException("down"));

        assertEquals(EquipResult.STORAGE_FAILED, equip(1).join());
        verify(storage, never()).equipSkill(any(), anyInt(), any(), any());
        verify(held, never()).setAmount(anyInt());
    }

    @Test
    @DisplayName("An item that left the hand during the read is not stored")
    void testMovedItemIsNotStored() {
        CompletableFuture<EquipResult> result = equip(1);
        when(inventory.getItemInMainHand()).thenReturn(mock(ItemStack.class));
        slots.complete(Map.of());

        assertEquals(EquipResult.ITEM_MOVED, result.join());
        verify(storage, never()).equipSkill(any(), anyInt(), any(), any());
    }

    @Test
    @DisplayName("An item of another profession is refused before storage is touched")
    void testWrongProfession() {
        assertEquals(EquipResult.WRONG_PROFESSION, service("archer").equip(player, 1, held).join());
        verifyNoInteractions(storage);
    }
}
