package io.github.mcoriax.mcidentityskill.bukkit.util;

import io.github.mcoriax.mcidentityskill.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityskill.api.model.SkillAccessResult;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

/**
 * Player facing messages, and the sanitising every item-derived value goes
 * through before reaching a chat window.
 *
 * <p>A skill item's stored strings can be authored by anyone with NBT access, so
 * they are stripped of formatting codes before display. Otherwise a crafted
 * item name could inject colour or formatting into someone else's screen.</p>
 */
public final class Messages {

    /**
     * Prefix shown before every message this plugin sends.
     */
    public static final String PREFIX = ChatColor.DARK_AQUA + "[Skill] " + ChatColor.RESET;

    private Messages() {
    }

    /**
     * Sends an informational message.
     * @param sender The recipient.
     * @param message The message body.
     */
    public static void info(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + ChatColor.GRAY + message);
    }

    /**
     * Sends a success message.
     * @param sender The recipient.
     * @param message The message body.
     */
    public static void success(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + ChatColor.GREEN + message);
    }

    /**
     * Sends an error message.
     * @param sender The recipient.
     * @param message The message body.
     */
    public static void error(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + ChatColor.RED + message);
    }

    /**
     * Tells a player why a skill item was denied.
     *
     * <p>Every denial names the profession the item requires, so a player can
     * tell an item they will never be able to use from one they only need to
     * swap profession for.</p>
     *
     * @param sender The player to tell.
     * @param result The outcome of the access check.
     */
    public static void denied(CommandSender sender, SkillAccessResult result) {
        switch (result.access()) {
            case MALFORMED_SKILL_ITEM -> error(sender,
                    "This skill item is incomplete and cannot be used.");
            case NO_ACTIVE_PROFESSION -> error(sender,
                    "You need an active " + ChatColor.WHITE + sanitize(result.requiredProfession())
                            + ChatColor.RED + " profession to use this skill.");
            case PROFESSION_MISMATCH -> error(sender,
                    "This skill belongs to the " + ChatColor.WHITE + sanitize(result.requiredProfession())
                            + ChatColor.RED + " profession, but you are playing as "
                            + ChatColor.WHITE + sanitize(result.activeProfession()) + ChatColor.RED + ".");
            case BASE_PROFESSION -> error(sender,
                    "Your base " + ChatColor.WHITE + ActiveProfession.BASE_PROFESSION + ChatColor.RED
                            + " profession has no skills. Wear another profession to use one.");
            default -> error(sender, "You cannot use this skill item.");
        }
    }

    /**
     * Strips formatting codes from a value read off an item.
     * @param value The raw value; may be null.
     * @return The sanitised value, or {@code unknown} when absent.
     */
    public static String sanitize(String value) {
        if (value == null || value.isEmpty()) {
            return "unknown";
        }
        return ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', value));
    }
}
