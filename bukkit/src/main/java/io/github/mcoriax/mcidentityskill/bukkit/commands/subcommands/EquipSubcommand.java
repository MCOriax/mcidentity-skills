package io.github.mcoriax.mcidentityskill.bukkit.commands.subcommands;

import io.github.mcoriax.mcidentityskill.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskill.bukkit.SkillEquipService;
import io.github.mcoriax.mcidentityskill.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityskill.bukkit.util.EquipResultMessages;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * {@code /skill equip <slot>}: equips the held skill item into a slot.
 *
 * <p>Administrative, and kept only for the cases a click cannot cover:
 * scripting a slot from the console-facing tooling, or filling a slot for a
 * player who is troubleshooting one. Players equip in the menu instead.</p>
 *
 * <p>Deliberately offers no inverse: an equipped skill is permanent, so an
 * occupied slot is refused rather than replaced.</p>
 */
public final class EquipSubcommand implements SkillSubcommand {

    /**
     * The duplicate-skill refusal worded for the command.
     */
    private static final String DUPLICATE_MESSAGE =
            "That skill is already equipped in another slot. A skill can only be held in one slot.";

    /**
     * The runtime facade owning the item codec.
     */
    private final MCIdentitySkillService service;

    /**
     * Equip rules, or null when storage is unavailable.
     */
    private final SkillEquipService equipService;

    /**
     * @param service      The runtime facade.
     * @param equipService Equipped-skill rules, or null when storage is unavailable.
     */
    public EquipSubcommand(MCIdentitySkillService service, SkillEquipService equipService) {
        this.service = service;
        this.equipService = equipService;
    }

    @Override
    public String permission() {
        return Permissions.EQUIP;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can equip a skill.");
            return;
        }
        if (equipService == null) {
            Messages.error(player, "Equipped skills are unavailable: storage is not connected.");
            return;
        }
        if (args.length < 2) {
            Messages.error(player, "Usage: /skill equip <slot>");
            return;
        }
        int slot;
        try {
            slot = Integer.parseInt(args[1].trim());
        } catch (NumberFormatException e) {
            Messages.error(player, "Slot must be a number.");
            return;
        }

        ItemStack held = player.getInventory().getItemInMainHand();
        if (!service.codec().isSkillItem(held)) {
            Messages.error(player, "Hold the skill item you want to equip.");
            return;
        }

        equipService.equip(player, slot, held).thenAccept(result ->
                Schedulers.runForEntity(player, () ->
                        EquipResultMessages.apply(player, held, slot, result, DUPLICATE_MESSAGE)));
    }
}
