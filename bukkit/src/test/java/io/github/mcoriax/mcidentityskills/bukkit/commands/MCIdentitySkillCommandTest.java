package io.github.mcoriax.mcidentityskills.bukkit.commands;

import io.github.mcoriax.mcidentityskills.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskills.bukkit.mythic.MythicSkillCaster;
import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * Tests that every {@code /skill} subcommand checks its own permission node.
 *
 * <p>A refusal must stop the handler, not merely print a warning before it
 * runs, and a sender granted one subcommand's node must be able to run it
 * without also holding the {@code .admin} parent.</p>
 */
class MCIdentitySkillCommandTest {

    /**
     * Builds the executor over mocks that record any work a handler does.
     *
     * @param service The runtime facade the handlers would touch.
     * @return The executor under test.
     */
    private static MCIdentitySkillCommand command(MCIdentitySkillService service) {
        return new MCIdentitySkillCommand(service, mock(MythicSkillCaster.class), null, null, null);
    }

    /**
     * Runs one command line for a sender.
     *
     * @param sender The sender.
     * @param args   The arguments after {@code /skill}.
     */
    private static void run(CommandSender sender, String... args) {
        MCIdentitySkillService service = mock(MCIdentitySkillService.class);
        boolean handled = command(service).onCommand(sender, mock(Command.class), "skill", args);
        assertTrue(handled, "the executor reports its own usage, so it always claims the command");
        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("A sender without a subcommand's node is refused before the handler runs")
    void testDeniedSubcommandsStopBeforeHandler() {
        for (String subcommand : new String[] {"info", "give", "clear", "equip"}) {
            CommandSender sender = mock(CommandSender.class);
            run(sender, subcommand, "Steve", "quarry_sense", "miner");
            verify(sender).sendMessage(contains("do not have permission"));
            verify(sender, never()).sendMessage(contains("Usage"));
            verify(sender, never()).sendMessage(contains("Only a player"));
        }
    }

    @Test
    @DisplayName("A sender without the menu node is refused the bare command")
    void testDeniedMenu() {
        CommandSender sender = mock(CommandSender.class);
        run(sender);
        verify(sender).sendMessage(contains("do not have permission"));
        verify(sender, never()).sendMessage(contains("Only a player"));
    }

    @Test
    @DisplayName("The give node alone runs give, without the admin parent")
    void testGiveNodeSufficient() {
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission(Permissions.GIVE)).thenReturn(true);
        run(sender, "give", "Steve");
        verify(sender).sendMessage(contains("Usage: /skill give"));
        verify(sender, never()).sendMessage(contains("do not have permission"));
    }

    @Test
    @DisplayName("The clear node alone reaches the clear handler, without the admin parent")
    void testClearNodeSufficient() {
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission(Permissions.CLEAR)).thenReturn(true);
        run(sender, "clear");
        verify(sender).sendMessage(contains("Only a player can clear"));
        verify(sender, never()).sendMessage(contains("do not have permission"));
    }
}
