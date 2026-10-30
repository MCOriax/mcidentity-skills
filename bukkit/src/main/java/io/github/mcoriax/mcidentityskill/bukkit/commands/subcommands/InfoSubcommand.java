package io.github.mcoriax.mcidentityskill.bukkit.commands.subcommands;

import io.github.mcoriax.mcidentityskill.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskill.bukkit.commands.utils.DescribeSkillItem;
import io.github.mcoriax.mcidentityskill.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * {@code /skill info}: shows what the held item stores.
 */
public final class InfoSubcommand implements SkillSubcommand {

    /**
     * The runtime facade reading the held item.
     */
    private final MCIdentitySkillService service;

    /**
     * @param service The runtime facade.
     */
    public InfoSubcommand(MCIdentitySkillService service) {
        this.service = service;
    }

    @Override
    public String permission() {
        return Permissions.INFO;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can inspect a held item.");
            return;
        }
        DescribeSkillItem.execute(service, player);
    }
}
