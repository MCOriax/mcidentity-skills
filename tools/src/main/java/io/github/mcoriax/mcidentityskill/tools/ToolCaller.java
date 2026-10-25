package io.github.mcoriax.mcidentityskill.tools;

import java.util.Optional;
import java.util.UUID;

/**
 * The account an AI tool call is made for, copied off MCAgents' {@code AIAccount}.
 *
 * <p>Only the two fields a tool needs to decide whose data it may read are kept;
 * the stored token never leaves MCAgents.</p>
 *
 * @param accountType The caller type, for example {@code player} or {@code server};
 *                    may be null when MCAgents passed no account.
 * @param accountUuid The caller's UUID within that type, as text; may be null.
 */
public record ToolCaller(String accountType, String accountUuid) {

    /**
     * The MCAgents caller type of an in-game player.
     */
    public static final String PLAYER_TYPE = "player";

    /**
     * Whether the caller is declared as a player.
     *
     * <p>A declaration only: whether that player is online is for the port to
     * answer.</p>
     *
     * @return True when the type is {@value #PLAYER_TYPE} and the UUID parses.
     */
    public boolean isPlayer() {
        return PLAYER_TYPE.equalsIgnoreCase(accountType) && playerUuid().isPresent();
    }

    /**
     * The caller's UUID, when it is a well formed one.
     *
     * @return The parsed UUID, or empty when absent or malformed.
     */
    public Optional<UUID> playerUuid() {
        if (accountUuid == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(accountUuid.trim()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
