package io.github.mcoriax.mcidentityskill.bukkit.commands.subcommands;

import io.github.mcoriax.mcidentityskill.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskill.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * {@code /skill clear}: strips skill data from the held item.
 */
public final class ClearSubcommand implements SkillSubcommand {

    /**
     * The runtime facade owning the item codec.
     */
    private final MCIdentitySkillService service;

    /**
     * @param service The runtime facade.
     */
    public ClearSubcommand(MCIdentitySkillService service) {
        this.service = service;
    }

    @Override
    public String permission() {
        return Permissions.CLEAR;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can clear a held item.");
            return;
        }

        ItemStack held = player.getInventory().getItemInMainHand();
        if (!service.isSkillItem(held)) {
            Messages.info(player, "The item in your hand is not a skill item.");
            return;
        }

        if (service.codec().clear(held)) {
            Messages.success(player, "Removed the skill data from the item in your hand.");
        } else {
            Messages.error(player, "That item cannot store skill data.");
        }
    }
}
