package io.github.mcoriax.mcidentityskills.bukkit.util;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Hands items to players.
 */
public final class PlayerItems {

    private PlayerItems() {
    }

    /**
     * Puts an item into a player's inventory and drops at their feet what does not
     * fit. Must run on the thread that owns the player.
     *
     * @param player The player.
     * @param item   The item.
     */
    public static void give(Player player, ItemStack item) {
        for (ItemStack left : player.getInventory().addItem(item).values()) {
            player.getWorld().dropItem(player.getLocation(), left);
        }
    }
}
