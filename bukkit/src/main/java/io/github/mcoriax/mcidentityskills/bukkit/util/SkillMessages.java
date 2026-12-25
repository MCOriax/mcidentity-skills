package io.github.mcoriax.mcidentityskills.bukkit.util;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcoriax.mcidentityskills.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityskills.api.model.SkillAccessResult;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

/**
 * The plugin's chat messages.
 */
public final class SkillMessages {

    /**
     * Sends lines carrying the plugin's prefix.
     */
    public static final Messages CHAT = Messages.of(ChatColor.DARK_AQUA, "Skill");

    private SkillMessages() {
    }

    /**
     * Explains why a skill item was refused, naming the profession it requires.
     *
     * @param sender The recipient.
     * @param result The denied access check.
     */
    public static void denied(CommandSender sender, SkillAccessResult result) {
        String required = ChatColor.WHITE + Messages.plain(result.requiredProfession()) + ChatColor.RED;
        CHAT.error(sender, switch (result.access()) {
            case MALFORMED_SKILL_ITEM -> "This skill item is incomplete or was not made by this server, so it cannot be used.";
            case NO_ACTIVE_PROFESSION -> "You need an active " + required + " profession to use this skill.";
            case PROFESSION_MISMATCH -> "This skill belongs to the " + required
                    + " profession, but you are playing as " + ChatColor.WHITE
                    + Messages.plain(result.activeProfession()) + ChatColor.RED + ".";
            case BASE_PROFESSION -> "Your base " + ChatColor.WHITE + ActiveProfession.BASE_PROFESSION
                    + ChatColor.RED + " profession has no skills. Wear another profession to use one.";
            default -> "You cannot use this skill item.";
        });
    }
}
