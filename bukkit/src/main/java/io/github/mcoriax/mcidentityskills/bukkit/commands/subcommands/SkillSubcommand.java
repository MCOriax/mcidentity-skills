package io.github.mcoriax.mcidentityskills.bukkit.commands.subcommands;

import org.bukkit.command.CommandSender;

/**
 * One {@code /skill} subcommand: the node it requires and what it does.
 *
 * <p>The executor checks {@link #permission()} before calling
 * {@link #execute}, so a handler never runs for a sender without its node.</p>
 */
public interface SkillSubcommand {

    /**
     * The permission node a sender must hold to run this subcommand.
     *
     * @return The node.
     */
    String permission();

    /**
     * Runs the subcommand. Usage problems are reported to the sender directly.
     *
     * @param sender The command sender, already checked against the node.
     * @param args   The raw arguments, the subcommand name included.
     */
    void execute(CommandSender sender, String[] args);
}
