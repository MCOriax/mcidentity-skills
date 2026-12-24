package io.github.mcoriax.mcidentityskills.bukkit.tabcompleter;

import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * Tests that {@code /skill} completion offers only what the sender may run.
 */
class MCIdentitySkillTabCompleterTest {

    /**
     * Completes one argument line for a sender.
     *
     * @param sender The sender.
     * @param args   The arguments typed so far.
     * @return The completions.
     */
    private static List<String> complete(CommandSender sender, String... args) {
        return new MCIdentitySkillTabCompleter().onTabComplete(sender, mock(Command.class), "skill", args);
    }

    @Test
    @DisplayName("A player holding no subcommand node is offered nothing")
    void testPlayerOfferedNothing() {
        CommandSender sender = mock(CommandSender.class);
        assertTrue(complete(sender, "").isEmpty());
        assertTrue(complete(sender, "equip", "").isEmpty());
    }

    @Test
    @DisplayName("Only the subcommands whose node the sender holds are offered")
    void testOnlyHeldNodesOffered() {
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission(Permissions.INFO)).thenReturn(true);
        when(sender.hasPermission(Permissions.EQUIP)).thenReturn(true);
        assertEquals(List.of("info", "equip"), complete(sender, ""));
        assertEquals(List.of("equip"), complete(sender, "eq"));
    }

    @Test
    @DisplayName("Arguments of a subcommand the sender lacks are not completed")
    void testArgumentsOfDeniedSubcommandHidden() {
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission(Permissions.GIVE)).thenReturn(true);
        assertTrue(complete(sender, "equip", "").isEmpty());
    }

    @Test
    @DisplayName("Slots are completed for a sender holding the equip node")
    void testEquipSlotsCompleted() {
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission(Permissions.EQUIP)).thenReturn(true);
        assertTrue(complete(sender, "EQUIP", "1").contains("1"));
    }
}
