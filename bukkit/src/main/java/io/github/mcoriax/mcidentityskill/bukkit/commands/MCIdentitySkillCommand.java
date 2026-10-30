package io.github.mcoriax.mcidentityskill.bukkit.commands;

import io.github.mcoriax.mcidentityskill.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskill.bukkit.SkillEquipService;
import io.github.mcoriax.mcidentityskill.bukkit.commands.subcommands.ClearSubcommand;
import io.github.mcoriax.mcidentityskill.bukkit.commands.subcommands.EquipSubcommand;
import io.github.mcoriax.mcidentityskill.bukkit.commands.subcommands.GiveSubcommand;
import io.github.mcoriax.mcidentityskill.bukkit.commands.subcommands.InfoSubcommand;
import io.github.mcoriax.mcidentityskill.bukkit.commands.subcommands.MenuSubcommand;
import io.github.mcoriax.mcidentityskill.bukkit.commands.subcommands.SkillSubcommand;
import io.github.mcoriax.mcidentityskill.bukkit.commands.utils.SendHelp;
import io.github.mcoriax.mcidentityskill.bukkit.mythic.MythicSkillCaster;
import io.github.mcoriax.mcidentityskill.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Executor for {@code /skill}.
 *
 * <p>A bare {@code /skill} opens the menu, and that is the entire player-facing
 * surface: a player's only job is to equip a skill item, which the menu does.
 * Every subcommand below it is administrative and defaults to operators only,
 * so a player has one command to learn and no arguments to remember.</p>
 *
 * <p>This class only routes: each subcommand is its own handler in
 * {@code commands/subcommands}, and the node it names is checked here before
 * the handler runs.</p>
 */
public final class MCIdentitySkillCommand implements CommandExecutor {

    /**
     * The parent node granting every administrative subcommand. Each
     * subcommand checks its own child node, which this parent grants.
     */
    public static final String ADMIN_PERMISSION = Permissions.ADMIN;

    /**
     * The bare command's handler.
     */
    private final SkillSubcommand menu;

    /**
     * The administrative subcommands by name.
     */
    private final Map<String, SkillSubcommand> subcommands;

    /**
     * @param service      The runtime facade.
     * @param caster       Used to validate skill IDs at creation time.
     * @param equipService Equipped-skill rules, or null when storage is unavailable.
     */
    public MCIdentitySkillCommand(MCIdentitySkillService service, MythicSkillCaster caster,
                                  SkillEquipService equipService) {
        Objects.requireNonNull(service, "service");
        Objects.requireNonNull(caster, "caster");
        this.menu = new MenuSubcommand(equipService);
        this.subcommands = Map.of(
                "info", new InfoSubcommand(service),
                "give", new GiveSubcommand(service, caster),
                "clear", new ClearSubcommand(service),
                "equip", new EquipSubcommand(service, equipService));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // The bare command is the player's whole surface, so it opens the menu
        // rather than printing a list of subcommands they cannot run.
        SkillSubcommand subcommand = args.length == 0
                ? menu
                : subcommands.get(args[0].toLowerCase(Locale.ROOT));
        if (subcommand == null) {
            SendHelp.execute(sender);
        } else if (!denied(sender, subcommand.permission())) {
            subcommand.execute(sender, args);
        }
        return true;
    }

    /**
     * Refuses a sender that lacks a permission node, telling them so.
     *
     * @param sender The command sender.
     * @param node   The permission node required.
     * @return True when the sender lacks the node and was refused.
     */
    private static boolean denied(CommandSender sender, String node) {
        if (sender.hasPermission(node)) {
            return false;
        }
        Messages.error(sender, "You do not have permission to do that.");
        return true;
    }
}
