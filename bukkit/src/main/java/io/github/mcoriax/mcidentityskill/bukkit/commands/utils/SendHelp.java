package io.github.mcoriax.mcidentityskill.bukkit.commands.utils;

import io.github.mcoriax.mcidentityskill.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

/**
 * Prints the {@code /skill} usage summary.
 *
 * <p>Only lists what the reader can actually run. A player's summary is one
 * line, because a player has one command; the administrative subcommands are
 * added for a sender holding the admin node. Listing commands a player is
 * refused would teach them a surface that is not theirs.</p>
 */
public final class SendHelp {

    private SendHelp() {
    }

    /**
     * Sends the help text.
     * @param sender The recipient.
     */
    public static void execute(CommandSender sender) {
        Messages.info(sender, "Skill items store their data on the item itself.");
        sender.sendMessage(ChatColor.GRAY + "  /skill"
                + ChatColor.DARK_GRAY + " — open your skill menu, then click an empty"
                + " slot while holding a skill item to equip it");

        if (!sender.hasPermission(Permissions.ADMIN)) {
            return;
        }

        sender.sendMessage(ChatColor.GRAY + "  /skill info"
                + ChatColor.DARK_GRAY + " — show what the item in your hand stores");
        sender.sendMessage(ChatColor.GRAY + "  /skill equip <slot>"
                + ChatColor.DARK_GRAY + " — equip the held skill permanently into a slot");
        sender.sendMessage(ChatColor.GRAY + "  /skill give <player> <skill> <profession> [cooldown]"
                + ChatColor.DARK_GRAY + " — create a skill item");
        sender.sendMessage(ChatColor.GRAY + "  /skill clear"
                + ChatColor.DARK_GRAY + " — strip skill data from the item in your hand");
    }
}
