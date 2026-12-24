package io.github.mcoriax.mcidentityskills.bukkit.commands.subcommands;

import io.github.mcoriax.mcidentityskills.bukkit.gui.SkillMenu;
import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages.CHAT;

/**
 * The bare {@code /skill}: opens the sender's skill menu.
 *
 * <p>This is the only thing a player needs the command for; equipping is a
 * click inside the menu it opens.</p>
 */
public final class MenuSubcommand implements SkillSubcommand {

    private final SkillMenu menu;

    /**
     * @param menu The skill menu.
     */
    public MenuSubcommand(SkillMenu menu) {
        this.menu = menu;
    }

    @Override
    public String permission() {
        return Permissions.GUI;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (sender instanceof Player player) {
            menu.open(player);
        } else {
            CHAT.error(sender, "Only a player can open the skill menu.");
        }
    }
}
