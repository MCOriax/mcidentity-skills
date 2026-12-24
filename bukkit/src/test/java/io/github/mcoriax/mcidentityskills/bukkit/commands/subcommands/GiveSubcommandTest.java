package io.github.mcoriax.mcidentityskills.bukkit.commands.subcommands;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

/**
 * Tests who {@code /skill give} answers.
 */
class GiveSubcommandTest {

    @Test
    @DisplayName("The administrator, not the target, is told why no item was created")
    void testProblemsGoToTheSender() {
        Player target = mock(Player.class);
        Server server = mock(Server.class);
        when(server.getPlayerExact("Steve")).thenReturn(target);
        CommandSender sender = mock(CommandSender.class);
        when(sender.getServer()).thenReturn(server);

        new GiveSubcommand(null, null, mock(PlatformScheduler.class))
                .execute(sender, new String[] {"give", "Steve", " ", "miner"});

        verify(sender).sendMessage(contains("Could not create the skill item"));
        verify(target, never()).sendMessage(anyString());
    }
}
