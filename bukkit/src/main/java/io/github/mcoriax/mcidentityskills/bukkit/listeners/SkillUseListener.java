package io.github.mcoriax.mcidentityskills.bukkit.listeners;

import io.github.mcoriax.mcidentityskills.bukkit.MCIdentitySkillService;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

/**
 * Casts a skill item's MythicMobs skill when its holder is allowed to use it.
 *
 * <p>A right-click with a skill item in the main hand is the trigger. The
 * profession check runs first and denies before anything reaches MythicMobs, so
 * a player in the wrong profession never casts — not even a skill that would
 * have failed for another reason.</p>
 *
 * <p>Skill items are also inert as ordinary items: a right-click that casts is
 * cancelled so the item's normal behaviour (placing a block, eating, opening a
 * container) does not fire alongside the skill.</p>
 */
public final class SkillUseListener implements Listener {

    private final MCIdentitySkillService service;

    /**
     * @param service The runtime facade performing the check and the cast.
     */
    public SkillUseListener(MCIdentitySkillService service) {
        this.service = Objects.requireNonNull(service, "service");
    }

    /**
     * Handles a right-click with a skill item.
     *
     * <p>A click in the air always counts as cancelled, so another plugin's refusal
     * is read from the item's own result.</p>
     * @param event The interaction.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        // Only the main hand, so a single right-click is not processed twice.
        if (event.getHand() != EquipmentSlot.HAND || event.useItemInHand() == Event.Result.DENY) {
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        ItemStack item = event.getItem();
        if (!service.isSkillItem(item)) {
            return;
        }

        // The item is ours either way, so its vanilla behaviour is suppressed
        // whether the cast succeeded or the profession check denied it.
        event.setCancelled(true);
        service.tryUse(event.getPlayer(), item);
    }
}
