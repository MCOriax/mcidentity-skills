package io.github.mcoriax.mcidentityskill.bukkit.event;

import io.github.mcoriax.mcidentityskill.api.model.SkillData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;

/**
 * Base class for all MCIdentitySkill related events.
 * Supports Folia's asynchronous execution context.
 */
public abstract class MCIdentitySkillEvent extends Event {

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
}
