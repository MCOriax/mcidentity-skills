package io.github.mcoriax.mcidentityskills.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** The operator tools: give a skill item to a named player, and equip the skill item the caller holds. */
public final class SkillChangeTools {

    private SkillChangeTools() {
    }

    public static List<AgentTool> all(SkillToolPort port) {
        return List.of(
                new SkillChangeTool("give_skill_item",
                        "Gives an online player a new skill item that casts a MythicMobs skill for one profession.",
                        "{\"type\":\"object\",\"properties\":{"
                                + "\"player\":{\"type\":\"string\",\"description\":\"Name or UUID of an online player\"},"
                                + "\"skill\":{\"type\":\"string\",\"description\":\"MythicMobs skill code\"},"
                                + "\"profession\":{\"type\":\"string\",\"description\":\"Profession code\"},"
                                + "\"cooldown\":{\"type\":\"integer\",\"description\":\"Seconds\"}},"
                                + "\"required\":[\"player\",\"skill\",\"profession\"],\"additionalProperties\":false}",
                        List.of("mcidentity_skill", AgentTool.REWARD_CATEGORY),
                        (arguments, caller) -> give(port, arguments)),
                new SkillChangeTool("equip_held_skill",
                        "Equips the skill item the calling player holds into an empty slot. It is permanent.",
                        "{\"type\":\"object\",\"properties\":{\"slot\":{\"type\":\"integer\",\"minimum\":1}},"
                                + "\"required\":[\"slot\"],\"additionalProperties\":false}",
                        List.of("mcidentity_skill"), (arguments, caller) -> equip(port, arguments, caller)));
    }

    private static CompletableFuture<String> give(SkillToolPort port, Map<String, Object> arguments) {
        SkillData skill = new SkillData(text(arguments, "skill"), text(arguments, "profession"), null, null,
                arguments.get("cooldown") == null ? 0 : number(arguments, "cooldown"));
        UUID player = port.findOnline(text(arguments, "player")).orElse(null);
        if (player == null) {
            return CompletableFuture.completedFuture("Error: that player is not online.");
        }
        return port.give(player, skill).thenApply(given -> given
                ? "Gave the skill item." : "Error: the skill item could not be given.");
    }

    private static CompletableFuture<String> equip(SkillToolPort port, Map<String, Object> arguments, ToolCaller caller) {
        UUID player = caller.playerUuid().filter(port::isOnlinePlayer).orElse(null);
        if (player == null) {
            return CompletableFuture.completedFuture("Error: equip_held_skill is only available to an in-game player.");
        }
        return port.equipHeld(player, number(arguments, "slot")).thenApply(result -> "Equip result: " + result.name());
    }

    private static String text(Map<String, Object> arguments, String name) {
        Object value = arguments.get(name);
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException("missing " + name);
        }
        return value.toString().trim();
    }

    private static int number(Map<String, Object> arguments, String name) {
        return Integer.parseInt(text(arguments, name).replaceFirst("\\.0$", ""));
    }
}
