package io.github.mcoriax.mcidentityskills.bukkit.listeners;

import io.github.mcoriax.mcidentityskills.bukkit.MCIdentitySkillService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

/**
 * Blocks a player from equipping a skill item their active profession does not
 * allow.
 *
 * <p>"Equipping" is covered at every door into a hand or an equipment slot:
 * moving the item there in an inventory, dragging it there, and selecting the
 * hotbar slot it already sits in. The last case matters because an item can
 * arrive in a hotbar slot without ever passing through this plugin — dropped by
 * a mob, pulled from a chest by a hopper, or held from before a player
 * swap.</p>
 *
 * <p>Every handler runs on the thread owning the player, so the persistent data
 * container read and the cancellation both happen where they belong with no
 * scheduler hop.</p>
 */
public final class SkillEquipListener implements Listener {

    private final MCIdentitySkillService service;

    /**
     * @param service The runtime facade performing the check.
     */
    public SkillEquipListener(MCIdentitySkillService service) {
        this.service = Objects.requireNonNull(service, "service");
    }

    /**
     * Blocks moving a disallowed skill item into a hand or equipment slot.
     * @param event The inventory click.
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        // The cursor item lands in the clicked slot; the hotbar-swap key moves
        // the item already held in the numbered slot. Either can put a skill
        // item into a slot the player is not allowed to hold it in.
        ItemStack incoming = event.getCursor();
        if (isBlocked(player, incoming)) {
            event.setCancelled(true);
            return;
        }

        if (event.getHotbarButton() >= 0) {
            ItemStack swapped = player.getInventory().getItem(event.getHotbarButton());
            if (isBlocked(player, swapped)) {
                event.setCancelled(true);
            }
        }
    }

    /**
     * Blocks dragging a disallowed skill item across inventory slots.
     * @param event The inventory drag.
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (isBlocked(player, event.getOldCursor())) {
            event.setCancelled(true);
        }
    }

    /**
     * Blocks selecting a hotbar slot holding a disallowed skill item.
     * @param event The held slot change.
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack selected = player.getInventory().getItem(event.getNewSlot());
        if (isBlocked(player, selected)) {
            event.setCancelled(true);
        }
    }

    /**
     * Forgets the player's finished cooldowns when they disconnect.
     * @param event The quit event.
     */
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        service.cooldowns().clearExpired(event.getPlayer().getUniqueId());
    }

    /**
     * Whether an item is a skill item this player may not equip.
     * @param player The player attempting the equip.
     * @param item The item involved; may be null.
     * @return True when the action must be cancelled.
     */
    private boolean isBlocked(Player player, ItemStack item) {
        return service.isSkillItem(item) && !service.tryEquip(player, item);
    }
}
