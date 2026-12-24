package io.github.mcoriax.mcidentityskills.bukkit.event;

import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;

/**
 * Base class for all MCIdentitySkills related events. Every one can be cancelled with a reason.
 * Supports Folia's asynchronous execution context.
 */
public abstract class MCIdentitySkillEvent extends Event implements Cancellable {

    /**
     * The player the event concerns.
     */
    private final Player player;

    /**
     * The skill item involved.
     */
    private final ItemStack item;

    /**
     * The skill data read from the item's persistent data container.
     */
    private final SkillData skill;

    /**
     * Whether the event is cancelled.
     */
    private boolean cancelled;

    /**
     * The reason for cancellation, shown to the player when set.
     */
    private String cancelReason;

    /**
     * Creates a new skill event.
     * Automatically determines if the event is asynchronous based on the current thread.
     * @param player The player involved.
     * @param item The skill item involved.
     * @param skill The skill data read from the item.
     */
    protected MCIdentitySkillEvent(Player player, ItemStack item, SkillData skill) {
        super(!Bukkit.isPrimaryThread());
        this.player = player;
        this.item = item;
        this.skill = skill;
    }

    /**
     * Gets the player involved in this event.
     * @return The player.
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Gets the skill item involved in this event.
     * @return The item.
     */
    public ItemStack getItem() {
        return item;
    }

    /**
     * Gets the skill data stored on the item.
     * @return The skill data.
     */
    public SkillData getSkill() {
        return skill;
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
}
