package io.github.mcoriax.mcidentityskill.bukkit.commands;

import io.github.mcoriax.mcidentityskill.bukkit.permission.Permissions;

import io.github.mcoriax.mcidentityskill.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskill.bukkit.commands.utils.CreateSkillItem;
import io.github.mcoriax.mcidentityskill.bukkit.commands.utils.DescribeSkillItem;
import io.github.mcoriax.mcidentityskill.bukkit.commands.utils.SendHelp;
import io.github.mcoriax.mcidentityskill.bukkit.mythic.MythicSkillCaster;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
import org.bukkit.command.Command;
import io.github.mcoriax.mcidentityskill.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityskill.bukkit.SkillEquipService;
import io.github.mcoriax.mcidentityskill.bukkit.gui.OpenSkillGui;
import io.github.mcoriax.mcidentityskill.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.Schedulers;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

/**
 * Executor for {@code /skill}.
 *
 * <p>A bare {@code /skill} opens the menu, and that is the entire player-facing
 * surface: a player's only job is to equip a skill item, which the menu does.
 * Every subcommand below it is administrative and defaults to operators only,
 * so a player has one command to learn and no arguments to remember.</p>
 *
 * <p>Each subcommand delegates to a single-purpose helper in
 * {@code commands/utils}, so this class only resolves arguments and permissions.</p>
 */
public final class MCIdentitySkillCommand implements CommandExecutor {

    /**
     * Permission required by the administrative subcommands.
     */
    public static final String ADMIN_PERMISSION = Permissions.ADMIN;

    private final MCIdentitySkillService service;
    private final MythicSkillCaster caster;

    /**
     * Equip rules and slot reads. Null when the storage layer failed to bind,
     * in which case the slot subcommands report that rather than throwing.
     */
    private final SkillEquipService equipService;

    /**
     * @param service      The runtime facade.
     * @param caster       Used to validate skill IDs at creation time.
     * @param equipService Equipped-skill rules, or null when storage is unavailable.
     */
    public MCIdentitySkillCommand(MCIdentitySkillService service, MythicSkillCaster caster,
                                  SkillEquipService equipService) {
        this.service = Objects.requireNonNull(service, "service");
        this.caster = Objects.requireNonNull(caster, "caster");
        this.equipService = equipService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // The bare command is the player's whole surface, so it opens the menu
        // rather than printing a list of subcommands they cannot run.
        if (args.length == 0) {
            return require(sender, Permissions.GUI) && handleGui(sender);
        }

        return switch (args[0].toLowerCase()) {
            case "info" -> require(sender, Permissions.INFO) && handleInfo(sender);
            case "give" -> require(sender, Permissions.GIVE) && handleGive(sender, args);
            case "clear" -> require(sender, Permissions.CLEAR) && handleClear(sender);
            case "equip" -> require(sender, Permissions.EQUIP) && handleEquip(sender, args);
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

    /**
     * Opens the skill menu for the identity the sender is wearing.
     *
     * <p>Reached by a bare {@code /skill}. This is the only thing a player needs
     * the command for; equipping is a click inside the menu it opens.</p>
     *
     * @param sender The command sender.
     * @return Always true.
     */
    private boolean handleGui(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can open the skill menu.");
            return true;
        }
        if (equipService == null) {
            Messages.error(player, "Equipped skills are unavailable: storage is not connected.");
            return true;
        }
        ActiveIdentity identity = equipService.activeIdentity(player).orElse(null);
        if (identity == null) {
            Messages.error(player, "You must be wearing an identity to manage skills.");
            return true;
        }
        // Answered before the storage read: the base profession has no skills
        // to show, so there is nothing worth asking the database for.
        if (identity.isBaseProfession()) {
            Messages.error(player, "Your base " + ActiveIdentity.BASE_PROFESSION
                    + " identity has no skill menu. Wear an identity with a profession first.");
            return true;
        }
        equipService.equipped(identity.identityUuid()).thenAccept(equipped ->
                Schedulers.runForEntity(player, () ->
                        OpenSkillGui.show(player, identity, equipped)));
        return true;
    }

    /**
     * Equips the held skill item into a slot.
     *
     * <p>Administrative, and kept only for the cases a click cannot cover:
     * scripting a slot from the console-facing tooling, or filling a slot for a
     * player who is troubleshooting one. Players equip in the menu instead.</p>
     *
     * <p>Deliberately offers no inverse: an equipped skill is permanent, so an
     * occupied slot is refused rather than replaced.</p>
     *
     * @param sender The command sender.
     * @param args   The raw arguments.
     * @return Always true.
     */
    private boolean handleEquip(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can equip a skill.");
            return true;
        }
        if (equipService == null) {
            Messages.error(player, "Equipped skills are unavailable: storage is not connected.");
            return true;
        }
        if (args.length < 2) {
            Messages.error(player, "Usage: /skill equip <slot>");
            return true;
        }
        int slot;
        try {
            slot = Integer.parseInt(args[1].trim());
        } catch (NumberFormatException e) {
            Messages.error(player, "Slot must be a number.");
            return true;
        }

        ItemStack held = player.getInventory().getItemInMainHand();
        if (!service.codec().isSkillItem(held)) {
            Messages.error(player, "Hold the skill item you want to equip.");
            return true;
        }

        equipService.equip(player, slot, held).thenAccept(result ->
                Schedulers.runForEntity(player, () -> {
                    switch (result) {
                        case EQUIPPED -> {
                            held.setAmount(held.getAmount() - 1);
                            Messages.info(player, "Skill equipped into slot " + slot
                                    + ". Equipped skills are permanent.");
                        }
                        case SLOT_OCCUPIED -> Messages.error(player,
                                "Slot " + slot + " already holds a skill, and equipped skills cannot be removed.");
                        case DUPLICATE_SKILL -> Messages.error(player,
                                "That skill is already equipped in another slot. A skill can only be"
                                        + " held in one slot.");
                        case INVALID_SLOT -> Messages.error(player,
                                "Slot must be between 1 and " + SkillGuiLayout.slotCount() + ".");
                        case NO_IDENTITY -> Messages.error(player,
                                "You must be wearing an identity to equip a skill.");
                        case BASE_PROFESSION -> Messages.error(player,
                                "Your base " + ActiveIdentity.BASE_PROFESSION
                                        + " identity cannot equip skills. Wear an identity with a profession first.");
                        case UNREADABLE_ITEM -> Messages.error(player,
                                "That item could not be stored.");
                    }
                }));
        return true;
    }

    /**
     * Checks a permission, telling the sender when they lack it.
     *
     * <p>Returns true on success so a dispatch arm can read
     * {@code require(...) && handle(...)} and short-circuit cleanly.</p>
     *
     * @param sender The command sender.
     * @param node   The permission node required.
     * @return True when the sender holds the node.
     */
    private boolean require(CommandSender sender, String node) {
        if (sender.hasPermission(node)) {
            return true;
        }
        Messages.error(sender, "You do not have permission to do that.");
        return true;
    }
}
