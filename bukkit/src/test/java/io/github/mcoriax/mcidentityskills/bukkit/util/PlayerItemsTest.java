package io.github.mcoriax.mcidentityskills.bukkit.util;

import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

/**
 * Tests that {@link PlayerItems} never loses an item to a full inventory.
 */
class PlayerItemsTest {

    @Test
    @DisplayName("An item that does not fit is dropped at the player")
    void testLeftoverIsDropped() {
        ItemStack item = mock(ItemStack.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(inventory.addItem(item)).thenReturn(new HashMap<>(Map.of(0, item)));
        World world = mock(World.class);
        Player player = mock(Player.class);
        when(player.getInventory()).thenReturn(inventory);
        when(player.getWorld()).thenReturn(world);

        PlayerItems.give(player, item);

        verify(world).dropItem(player.getLocation(), item);
    }

    @Test
    @DisplayName("A dead player gets the item on the ground, not in an inventory the respawn empties")
    void testDeadPlayer() {
        ItemStack item = mock(ItemStack.class);
        World world = mock(World.class);
        Player player = mock(Player.class);
        when(player.isDead()).thenReturn(true);
        when(player.getWorld()).thenReturn(world);

        PlayerItems.give(player, item);

        verify(world).dropItem(player.getLocation(), item);
        verify(player, never()).getInventory();
    }
}
