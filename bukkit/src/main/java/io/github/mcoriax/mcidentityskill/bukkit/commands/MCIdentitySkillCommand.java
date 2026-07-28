package io.github.mcoriax.mcidentityskill.bukkit.commands;

import io.github.mcoriax.mcidentityskill.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskill.bukkit.commands.utils.CreateSkillItem;
import io.github.mcoriax.mcidentityskill.bukkit.commands.utils.DescribeSkillItem;
import io.github.mcoriax.mcidentityskill.bukkit.commands.utils.SendHelp;
import io.github.mcoriax.mcidentityskill.bukkit.mythic.MythicSkillCaster;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

/**
 * Executor for {@code /skill}.
 *
 * <p>Each subcommand delegates to a single-purpose helper in
 * {@code commands/utils}, so this class only resolves arguments and permissions.</p>
 */
public final class MCIdentitySkillCommand implements CommandExecutor {

    /**
     * Permission required by the administrative subcommands.
     */
    public static final String ADMIN_PERMISSION = "mcidentityskill.admin";

    private final MCIdentitySkillService service;
    private final MythicSkillCaster caster;

    /**
     * @param service The runtime facade.
     * @param caster  Used to validate skill IDs at creation time.
     */
    public MCIdentitySkillCommand(MCIdentitySkillService service, MythicSkillCaster caster) {
        this.service = Objects.requireNonNull(service, "service");
        this.caster = Objects.requireNonNull(caster, "caster");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            SendHelp.execute(sender);
            return true;
        }

        return switch (args[0].toLowerCase()) {
            case "info" -> handleInfo(sender);
            case "give" -> handleGive(sender, args);
            case "clear" -> handleClear(sender);
            default -> {
                SendHelp.execute(sender);
                yield true;
            }
        };
    }

    /**
     * Handles {@code /skill info}.
     * @param sender The command sender.
     * @return Always true; usage problems are reported directly.
     */
    private boolean handleInfo(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can inspect a held item.");
            return true;
        }
        DescribeSkillItem.execute(service, player);
        return true;
    }

    /**
     * Handles {@code /skill give <player> <skill> <profession> [cooldown]}.
     * @param sender The command sender.
     * @param args The raw arguments.
     * @return Always true; usage problems are reported directly.
     */
    private boolean handleGive(CommandSender sender, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            Messages.error(sender, "You do not have permission to create skill items.");
            return true;
        }
        if (args.length < 4) {
            Messages.error(sender, "Usage: /skill give <player> <skill> <profession> [cooldown]");
            return true;
        }

        Player target = sender.getServer().getPlayerExact(args[1]);
        if (target == null) {
            Messages.error(sender, "Player '" + args[1] + "' is not online.");
            return true;
        }

        int cooldown = 0;
        if (args.length >= 5) {
            try {
                cooldown = Integer.parseInt(args[4]);
            } catch (NumberFormatException e) {
                Messages.error(sender, "Cooldown must be a whole number of seconds: " + args[4]);
                return true;
            }
        }

        if (CreateSkillItem.execute(service, caster, target, args[2], args[3], cooldown)
                && !sender.equals(target)) {
            Messages.success(sender, "Gave a " + Messages.sanitize(args[3])
                    + " skill item to " + target.getName() + ".");
        }
        return true;
    }

    /**
     * Handles {@code /skill clear}.
     * @param sender The command sender.
     * @return Always true; usage problems are reported directly.
     */
    private boolean handleClear(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can clear a held item.");
            return true;
        }
        if (!player.hasPermission(ADMIN_PERMISSION)) {
            Messages.error(player, "You do not have permission to edit skill items.");
            return true;
        }

        ItemStack held = player.getInventory().getItemInMainHand();
        if (!service.isSkillItem(held)) {
            Messages.info(player, "The item in your hand is not a skill item.");
            return true;
        }

        if (service.codec().clear(held)) {
            Messages.success(player, "Removed the skill data from the item in your hand.");
        } else {
            Messages.error(player, "That item cannot store skill data.");
        }
        return true;
    }
}
