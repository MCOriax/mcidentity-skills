package io.github.mcoriax.mcidentityskills.bukkit.commands.subcommands;

import io.github.mcoriax.mcidentityskills.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import static io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages.CHAT;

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
            CHAT.error(sender, "Only a player can clear a held item.");
            return;
        }

        ItemStack held = player.getInventory().getItemInMainHand();
        if (!service.isSkillItem(held)) {
            CHAT.info(player, "The item in your hand is not a skill item.");
            return;
        }

        if (service.codec().clear(held)) {
            CHAT.success(player, "Removed the skill data from the item in your hand.");
        } else {
            CHAT.error(player, "That item cannot store skill data.");
        }
    }
}
