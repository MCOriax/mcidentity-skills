package io.github.mcoriax.mcidentityskills.bukkit.commands.subcommands;

import io.github.mcoriax.mcidentityskills.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskills.bukkit.commands.utils.DescribeSkillItem;
import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages.CHAT;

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
            CHAT.error(sender, "Only a player can inspect a held item.");
            return;
        }
        DescribeSkillItem.execute(service, player);
    }
}
