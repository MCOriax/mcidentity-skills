package io.github.mcoriax.mcidentityskill.bukkit.tabcompleter;

import io.github.mcoriax.mcidentityskill.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskill.bukkit.permission.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tab completion for {@code /skill}.
 *
 * <p>Every subcommand is administrative, so a player is offered nothing: the
 * bare command is their whole surface, and completing names they would only be
 * refused would advertise a surface that is not theirs.</p>
 */
public final class MCIdentitySkillTabCompleter implements TabCompleter {

    /**
     * The administrative subcommands offered at the first argument.
     */
    private static final List<String> SUBCOMMANDS = List.of("info", "equip", "give", "clear");

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(Permissions.ADMIN)) {
            return List.of();
        }

        if (args.length == 1) {
            return matching(SUBCOMMANDS, args[0]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("equip")) {
            List<String> slots = new ArrayList<>();
            for (int slot = 1; slot <= SkillGuiLayout.slotCount(); slot++) {
                slots.add(String.valueOf(slot));
            }
            return matching(slots, args[1]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            List<String> names = new ArrayList<>();
            for (Player online : sender.getServer().getOnlinePlayers()) {
                names.add(online.getName());
            }
            return matching(names, args[1]);
        }

        // Skill IDs come from MythicMobs and professions from MCIdentity; both
        // are free-form here rather than completed, so a typo surfaces as a
        // warning at creation time instead of being hidden by a short list.
        return List.of();
    }

    /**
     * Filters candidates by a case-insensitive prefix.
     * @param candidates The full list.
     * @param prefix The typed prefix.
     * @return The matching candidates.
     */
    private static List<String> matching(List<String> candidates, String prefix) {
        String lowered = prefix.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String candidate : candidates) {
            if (candidate.toLowerCase(Locale.ROOT).startsWith(lowered)) {
                matches.add(candidate);
            }
        }
        return matches;
    }
}
