package io.github.mcoriax.mcidentityskill.bukkit.commands.utils;

import io.github.mcoriax.mcidentityskill.api.model.SkillData;
import io.github.mcoriax.mcidentityskill.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Reports what the item in a player's main hand actually stores, for
 * {@code /skill info}.
 *
 * <p>Useful precisely because there is no database to inspect: the only way to
 * see a skill's data is to read it off the item, and this is that read made
 * visible.</p>
 */
public final class DescribeSkillItem {

    private DescribeSkillItem() {
    }

    /**
     * Describes the held item to the player.
     * @param service The runtime facade owning the codec.
     * @param player The player whose held item is inspected.
     */
    public static void execute(MCIdentitySkillService service, Player player) {
        ItemStack held = player.getInventory().getItemInMainHand();

        if (!service.isSkillItem(held)) {
            Messages.info(player, "The item in your hand is not a skill item.");
            return;
        }

        SkillData skill = service.codec().read(held).orElse(null);
        if (skill == null) {
            Messages.error(player, "This item carries skill data that could not be read. "
                    + "It is treated as unusable.");
            return;
        }

        MCIdentitySkillService.Evaluation evaluation = service.check(player, held);

        Messages.info(player, "Skill item stored on this " + held.getType().name().toLowerCase() + ":");
        player.sendMessage(ChatColor.GRAY + "  Skill code: " + ChatColor.WHITE
                + Messages.sanitize(skill.skillCode()));
        player.sendMessage(ChatColor.GRAY + "  Profession: " + ChatColor.WHITE
                + Messages.sanitize(skill.profession()));
        player.sendMessage(ChatColor.GRAY + "  Cooldown: " + ChatColor.WHITE
                + (skill.hasCooldown() ? skill.cooldownSeconds() + "s" : "handled by MythicMobs"));
        player.sendMessage(ChatColor.GRAY + "  Usable by you: " + (evaluation.isAllowed()
                ? ChatColor.GREEN + "yes"
                : ChatColor.RED + "no (" + evaluation.result().access().name().toLowerCase() + ")"));
    }
}
