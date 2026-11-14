package io.github.mcoriax.mcidentityskill.bukkit.commands.subcommands;

import io.github.mcoriax.mcidentityskill.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityskill.bukkit.SkillEquipService;
import io.github.mcoriax.mcidentityskill.bukkit.gui.OpenSkillGui;
import io.github.mcoriax.mcidentityskill.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * The bare {@code /skill}: opens the skill menu for the player the sender is
 * wearing.
 *
 * <p>This is the only thing a player needs the command for; equipping is a
 * click inside the menu it opens.</p>
 */
public final class MenuSubcommand implements SkillSubcommand {

    /**
     * Equip rules and slot reads, or null when storage is unavailable.
     */
    private final SkillEquipService equipService;

    /**
     * @param equipService Equipped-skill rules, or null when storage is unavailable.
     */
    public MenuSubcommand(SkillEquipService equipService) {
        this.equipService = equipService;
    }

    @Override
    public String permission() {
        return Permissions.GUI;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can open the skill menu.");
            return;
        }
        if (equipService == null) {
            Messages.error(player, "Equipped skills are unavailable: storage is not connected.");
            return;
        }
        ActiveProfession worn = equipService.activeProfession(player).orElse(null);
        if (worn == null) {
            Messages.error(player, "You must be wearing a profession to manage skills.");
            return;
        }
        // Answered before the storage read: the base profession has no skills
        // to show, so there is nothing worth asking the database for.
        if (worn.isBaseProfession()) {
            Messages.error(player, "Your base " + ActiveProfession.BASE_PROFESSION
                    + " profession has no skill menu. Wear another profession first.");
            return;
        }
        OpenSkillGui.open(equipService, player, worn);
    }
}
