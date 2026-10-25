package io.github.mcoriax.mcidentityskill.tools;

import java.util.Optional;
import java.util.UUID;

/**
 * The shared fail-closed caller check for tools that read a player's own data.
 *
 * <p>No OP or permission node is involved: every tool here only reports the
 * caller's own data. What is checked is that the caller is a player at all and
 * is online; anything else — the server, a guild, an unparseable UUID, an
 * offline player — is refused.</p>
 */
final class PlayerCallers {

    private PlayerCallers() {
    }

    /**
     * Resolves the caller to an online player's UUID.
     *
     * @param caller The caller.
     * @param port   Answers whether the player is online.
     * @return The UUID, or empty when the caller must be refused.
     */
    static Optional<UUID> onlinePlayer(ToolCaller caller, SkillToolPort port) {
        if (caller == null || !caller.isPlayer()) {
            return Optional.empty();
        }
        return caller.playerUuid().filter(port::isOnlinePlayer);
    }

    /**
     * The refusal sent to a caller that is not an online player.
     *
     * @param toolName The tool refusing.
     * @return The error text.
     */
    static String refusal(String toolName) {
        return "Error: " + toolName + " is only available to an in-game player.";
    }

    /**
     * The explanation for a loadout that carries no skills.
     *
     * @param loadout The loadout.
     * @return The text, or null when the loadout is {@code READY}.
     */
    static String explainEmpty(SkillToolPort.Loadout loadout) {
        return switch (loadout.state()) {
            case READY -> null;
            case NO_IDENTITY -> "You are not wearing an identity, so you have no equipped skills.";
            case BASE_PROFESSION -> "Your active identity plays the base profession, which has no skills."
                    + " Choose a profession to equip skills.";
            case UNAVAILABLE -> "Error: Your equipped skills cannot be read right now. Try again shortly.";
        };
    }

    /**
     * Formats a duration in milliseconds as seconds with one decimal.
     *
     * @param millis The duration.
     * @return For example {@code 4.2s}.
     */
    static String seconds(long millis) {
        return String.format(java.util.Locale.ROOT, "%.1fs", millis / 1000.0);
    }
}
