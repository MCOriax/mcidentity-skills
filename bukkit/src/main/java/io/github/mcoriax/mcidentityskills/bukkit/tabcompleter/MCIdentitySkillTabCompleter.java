package io.github.mcoriax.mcidentityskills.bukkit.tabcompleter;

import io.github.mcoriax.mcidentityskills.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Tab completion for {@code /skill}.
 *
 * <p>Each subcommand is offered only to a sender holding that subcommand's own
 * node, so a player holding none of them is offered nothing: the bare command
 * is their whole surface, and completing names they would only be refused
 * would advertise a surface that is not theirs.</p>
 */
public final class MCIdentitySkillTabCompleter implements TabCompleter {

    /**
     * The administrative subcommands offered at the first argument, each with
     * the node a sender must hold to be offered it.
     */
    private static final Map<String, String> SUBCOMMANDS = subcommands();

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> allowed = new ArrayList<>();
            SUBCOMMANDS.forEach((name, node) -> {
                if (sender.hasPermission(node)) {
                    allowed.add(name);
                }
            });
            return matching(allowed, args[0]);
        }

        String node = args.length == 0 ? null : SUBCOMMANDS.get(args[0].toLowerCase(Locale.ROOT));
        if (node == null || !sender.hasPermission(node)) {
            return List.of();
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

        // Skill IDs come from MythicMobs and professions from MCIdentityProfessions; both
        // are free-form here rather than completed, so a typo surfaces as a
        // warning at creation time instead of being hidden by a short list.
        return List.of();
    }

    /**
     * Builds the subcommand table in the order they are offered.
     * @return Each subcommand mapped to its permission node.
     */
    private static Map<String, String> subcommands() {
        Map<String, String> subcommands = new LinkedHashMap<>();
        subcommands.put("info", Permissions.INFO);
        subcommands.put("equip", Permissions.EQUIP);
        subcommands.put("give", Permissions.GIVE);
        subcommands.put("clear", Permissions.CLEAR);
        return Collections.unmodifiableMap(subcommands);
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
