package io.github.mcoriax.mcidentityskill.bukkit.event;

import io.github.mcoriax.mcidentityskill.api.model.SkillData;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

/**
 * Fired when a player is about to equip a skill item whose profession
 * restriction has already been satisfied.
 *
 * <p>The profession check runs before this event, so a listener never has to
 * repeat it. Cancelling adds a further restriction of your own — the plugin
 * blocks the equip and tells the player.</p>
 */
public class MCIdentitySkillEquipEvent extends MCIdentitySkillEvent implements Cancellable {

    /**
     * The handlers for this event.
     */
    private static final HandlerList handlers = new HandlerList();

    /**
     * Whether the event is cancelled.
     */
    private boolean cancelled;

    /**
     * The reason for cancellation, shown to the player when set.
     */
    private String cancelReason;

    /**
     * Creates a new equip event.
     * @param player The player equipping the item.
     * @param item The skill item.
     * @param skill The skill data read from the item.
     */
    public MCIdentitySkillEquipEvent(Player player, ItemStack item, SkillData skill) {
        super(player, item, skill);
    }

    /**
     * Gets the reason for cancellation.
     * @return The cancel reason, or null when none was set.
     */
    public String getCancelReason() {
        return cancelReason;
    }

    /**
     * Sets the reason for cancellation, shown to the player.
     * @param cancelReason The cancel reason.
     */
    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    /**
     * Gets the handlers for this event.
     * @return The handler list.
     */
    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    /**
     * Gets the handler list for this event.
     * @return The handler list.
     */
    public static HandlerList getHandlerList() {
        return handlers;
    }
}
