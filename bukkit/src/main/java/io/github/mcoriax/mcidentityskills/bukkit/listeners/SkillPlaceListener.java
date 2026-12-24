package io.github.mcoriax.mcidentityskills.bukkit.listeners;

import io.github.mcoriax.mcidentityskills.bukkit.MCIdentitySkillService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

import java.util.Objects;

import static io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages.CHAT;

/**
 * Stops a skill item from ever being placed as a block.
 *
 * <p>A skill item is equipment: it is held and right-clicked to cast. It is
 * built on a player head, which vanilla treats as a placeable block, so without
 * this guard a player could set one down in the world — losing the item's
 * persistent data to a block state and leaving a head anyone could break and
 * pick up.</p>
 *
 * <p>{@link SkillUseListener} already cancels the right-click that would usually
 * place it, but that only covers the main hand and only while the interact event
 * reaches this plugin. Cancelling the placement itself closes the case for every
 * hand and every path, including any material an admin stamps skill data onto.</p>
 */
public final class SkillPlaceListener implements Listener {

    private final MCIdentitySkillService service;

    /**
     * @param service The runtime facade used to recognise a skill item.
     */
    public SkillPlaceListener(MCIdentitySkillService service) {
        this.service = Objects.requireNonNull(service, "service");
    }

    /**
     * Cancels placing a skill item.
     *
     * <p>Runs at the highest priority so the placement is refused before another
     * plugin acts on it, and applies to every skill item — a malformed one is
     * still ours, and still not a block.</p>
     *
     * @param event The block placement.
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!service.isSkillItem(event.getItemInHand())) {
            return;
        }
        event.setCancelled(true);
        CHAT.error(event.getPlayer(), "A skill item is equipment and cannot be placed.");
    }
}
