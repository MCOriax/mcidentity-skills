package io.github.mcoriax.mcidentityskills.bukkit.event;

import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import org.bukkit.entity.Player;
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
public class MCIdentitySkillEquipEvent extends MCIdentitySkillEvent {

    /**
     * The handlers for this event.
     */
    private static final HandlerList handlers = new HandlerList();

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
