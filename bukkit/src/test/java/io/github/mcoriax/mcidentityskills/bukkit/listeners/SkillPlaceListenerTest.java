package io.github.mcoriax.mcidentityskills.bukkit.listeners;

import io.github.mcoriax.mcidentityskills.bukkit.MCIdentitySkillService;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

/**
 * Tests that {@link SkillPlaceListener} refuses to let a skill item be placed.
 *
 * <p>Skill items are built on player heads, which vanilla treats as placeable
 * blocks. Placing one would strip the item into a block state and leave a head
 * anyone could break and pick up, so the placement is always cancelled.</p>
 */
class SkillPlaceListenerTest {

    @Test
    @DisplayName("Placing a skill item is cancelled and the player is told why")
    void testSkillItemPlacementCancelled() {
        MCIdentitySkillService service = mock(MCIdentitySkillService.class);
        ItemStack item = mock(ItemStack.class);
        Player player = mock(Player.class);
        BlockPlaceEvent event = mock(BlockPlaceEvent.class);

        when(service.isSkillItem(item)).thenReturn(true);
        when(event.getItemInHand()).thenReturn(item);
        when(event.getPlayer()).thenReturn(player);

        new SkillPlaceListener(service).onBlockPlace(event);

        verify(event).setCancelled(true);
        verify(player).sendMessage(contains("cannot be placed"));
    }

    @Test
    @DisplayName("Placing an ordinary block is left alone")
    void testOrdinaryPlacementAllowed() {
        MCIdentitySkillService service = mock(MCIdentitySkillService.class);
        ItemStack item = mock(ItemStack.class);
        BlockPlaceEvent event = mock(BlockPlaceEvent.class);

        when(service.isSkillItem(item)).thenReturn(false);
        when(event.getItemInHand()).thenReturn(item);

        new SkillPlaceListener(service).onBlockPlace(event);

        verify(event, never()).setCancelled(anyBoolean());
        verify(event, never()).getPlayer();
    }
}
