package io.github.mcoriax.mcidentityskills.bukkit.commands.utils;

import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import static io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages.CHAT;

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
        CHAT.info(sender, "Skill items store their data on the item itself.");
        sender.sendMessage(ChatColor.GRAY + "  /skill"
                + ChatColor.DARK_GRAY + " — open your skill menu, then click an empty"
                + " slot while holding a skill item to equip it");

        line(sender, Permissions.INFO, "/skill info", "show what the item in your hand stores");
        line(sender, Permissions.EQUIP, "/skill equip <slot>", "equip the held skill permanently into a slot");
        line(sender, Permissions.GIVE, "/skill give <player> <skill> <profession> [cooldown]",
                "create a skill item");
        line(sender, Permissions.CLEAR, "/skill clear", "strip skill data from the item in your hand");
        line(sender, Permissions.VERSION, "/skill version check", "check for a newer version");
    }

    /**
     * Sends one administrative help line, only to a sender holding its node.
     * @param sender      The recipient.
     * @param node        The node the subcommand checks.
     * @param usage       The command syntax.
     * @param description What the subcommand does.
     */
    private static void line(CommandSender sender, String node, String usage, String description) {
        if (sender.hasPermission(node)) {
            sender.sendMessage(ChatColor.GRAY + "  " + usage + ChatColor.DARK_GRAY + " — " + description);
        }
    }
}
