package io.github.mcoriax.mcidentityskills.common;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory re-use guard for skill items that declare their own cooldown.
 *
 * <p>Cooldowns are deliberately not persisted. MythicMobs owns real skill
 * cooldowns; the optional {@code cooldown_seconds} on an item is a light guard
 * against click-spam, and losing it on restart is the correct behaviour for
 * something that lives entirely in RAM.</p>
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
        expiryByPlayer
                .computeIfAbsent(playerUuid, uuid -> new ConcurrentHashMap<>())
                .put(skillCode.toLowerCase(Locale.ROOT), System.currentTimeMillis() + seconds * 1000L);
    }

    /**
     * Drops every cooldown held for a player, called when they disconnect so the
     * map does not grow with the session count.
     * @param playerUuid The player.
     */
    public void clear(UUID playerUuid) {
        expiryByPlayer.remove(playerUuid);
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
