package io.github.mcoriax.mcidentityskills.bukkit.event;

import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

/**
 * Fired when a player is about to cast a skill item whose profession
 * restriction has already been satisfied.
 *
 * <p>Fired before the skill is handed to MythicMobs. Cancelling stops the cast;
 * the skill is never sent, so MythicMobs never runs it.</p>
 */
public class MCIdentitySkillUseEvent extends MCIdentitySkillEvent {

    /**
     * The handlers for this event.
     */
    private static final HandlerList handlers = new HandlerList();

    /**
     * Creates a new use event.
     * @param player The player casting the skill.
     * @param item The skill item.
     * @param skill The skill data read from the item.
     */
    public MCIdentitySkillUseEvent(Player player, ItemStack item, SkillData skill) {
        super(player, item, skill);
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
