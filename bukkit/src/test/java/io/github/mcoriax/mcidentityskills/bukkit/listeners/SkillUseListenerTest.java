package io.github.mcoriax.mcidentityskills.bukkit.listeners;

import io.github.mcoriax.mcidentityskills.bukkit.MCIdentitySkillService;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SkillUseListenerTest {

    private final MCIdentitySkillService service = mock(MCIdentitySkillService.class);
    private final Player player = mock(Player.class);
    private final ItemStack item = mock(ItemStack.class);
    private final PlayerInteractEvent click = new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, item, null,
            null, EquipmentSlot.HAND);

    @BeforeEach
    void setUp() {
        when(service.isSkillItem(item)).thenReturn(true);
    }

    /** Bukkit reports a click in the air as cancelled, so the server must not filter it out. */
    @Test
    void aClickInTheAirCasts() throws NoSuchMethodException {
        assertTrue(click.isCancelled());
        assertFalse(SkillUseListener.class.getMethod("onInteract", PlayerInteractEvent.class)
                .getAnnotation(EventHandler.class).ignoreCancelled());

        new SkillUseListener(service).onInteract(click);

        verify(service).tryUse(player, item);
    }

    @Test
    void aClickAnotherPluginRefusedDoesNot() {
        click.setUseItemInHand(Event.Result.DENY);

        new SkillUseListener(service).onInteract(click);

        verify(service, never()).tryUse(any(), any());
    }
}
