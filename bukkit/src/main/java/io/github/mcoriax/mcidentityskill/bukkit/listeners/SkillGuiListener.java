package io.github.mcoriax.mcidentityskill.bukkit.listeners;

import io.github.mcoriax.mcidentityskill.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

/**
 * Handles clicks in the skill menu.
 *
 * <p>Every click is cancelled. That is what makes an equipped skill permanent:
 * a filled slot holds the real skill item, so without the cancel a player could
 * simply drag it out and unequip by hand. Cancelling first, then deciding what
 * the click meant, means no code path can accidentally hand the item back.</p>
 *
 * <p>Cancelling also protects the filler panes, which are ordinary stained
 * glass a player would otherwise walk away with a stack of.</p>
 */
public final class SkillGuiListener implements Listener {

    /**
     * Cancels interaction with the skill menu and applies the close button.
     *
     * @param event The inventory click.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!isSkillGui(event.getView().getTitle())) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot == SkillGuiLayout.CLOSE_SLOT) {
            player.closeInventory();
            return;
        }

        int skillSlot = SkillGuiLayout.skillSlot(slot);
        if (skillSlot > 0) {
            // An equipped skill is permanent, so say so plainly rather than
            // leaving the click looking like it failed.
            Messages.info(player, "Skill slot " + skillSlot
                    + ". An equipped skill cannot be removed.");
        }
    }

    /**
     * Cancels dragging across the skill menu.
     *
     * @param event The inventory drag.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (isSkillGui(event.getView().getTitle())) {
            event.setCancelled(true);
        }
    }

    /**
     * Whether an inventory title identifies the skill menu.
     *
     * @param title The inventory title.
     * @return True when this listener owns the menu.
     */
    private boolean isSkillGui(String title) {
        return SkillGuiLayout.TITLE.equals(title);
    }
}
