package io.github.mcoriax.mcidentityskills.common;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory re-use guard for skill items that declare their own cooldown.
 *
 * <p>A running cooldown outlives a disconnect, so a player cannot reconnect to
 * end it. A server restart ends it: MythicMobs owns real skill cooldowns.</p>
 *
 * <p>Entries are keyed by player and skill code, so two different skill items
 * never share a timer. Access is concurrent because Folia dispatches players on
 * different region threads.</p>
 */
public final class SkillCooldowns {

    private final Map<UUID, Map<String, Long>> expiryByPlayer = new ConcurrentHashMap<>();

    /**
     * Milliseconds left before the player may use the skill again.
     * @param playerUuid The player.
     * @param skillCode The skill ID.
     * @return Remaining milliseconds, or {@code 0} when the skill is ready.
     */
    public long remainingMillis(UUID playerUuid, String skillCode) {
        Map<String, Long> expiries = expiryByPlayer.get(playerUuid);
        if (expiries == null) {
            return 0L;
        }
        String code = skillCode.toLowerCase(Locale.ROOT);
        Long expiry = expiries.get(code);
        if (expiry == null) {
            return 0L;
        }
        long remaining = expiry - System.currentTimeMillis();
        if (remaining <= 0L) {
            expiries.remove(code);
            return 0L;
        }
        return remaining;
    }

    /**
     * Starts the cooldown for a skill.
     * @param playerUuid The player.
     * @param skillCode The skill ID.
     * @param seconds The cooldown length; values of zero or less are ignored.
     */
    public void start(UUID playerUuid, String skillCode, int seconds) {
        if (seconds <= 0) {
            return;
        }
        expiryByPlayer.compute(playerUuid, (uuid, running) -> {
            Map<String, Long> expiries = running == null ? new ConcurrentHashMap<>() : running;
            expiries.put(skillCode.toLowerCase(Locale.ROOT), System.currentTimeMillis() + seconds * 1000L);
            return expiries;
        });
    }

    /**
     * Forgets the cooldowns of a player that are over, called when they disconnect
     * so the map does not grow with the session count.
     * @param playerUuid The player.
     */
    public void clearExpired(UUID playerUuid) {
        long now = System.currentTimeMillis();
        expiryByPlayer.computeIfPresent(playerUuid, (uuid, expiries) -> {
            expiries.values().removeIf(expiry -> expiry <= now);
            return expiries.isEmpty() ? null : expiries;
        });
    }

    /**
     * Formats a remaining duration for display.
     * @param millis Remaining milliseconds.
     * @return A short human readable duration, e.g. {@code 4.2s}.
     */
    public static String format(long millis) {
        return String.format("%.1fs", millis / 1000.0);
    }
}
