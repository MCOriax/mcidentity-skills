package io.github.mcoriax.mcidentityskills.bukkit.mythic;

import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import io.lumine.mythic.bukkit.MythicBukkit;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The single point where this plugin talks to MythicMobs.
 *
 * <p>MythicMobs owns every skill behaviour: damage, targeting, particles, and
 * effect timing are all authored as MythicMobs skills. A skill item stores the
 * skill's ID, and casting one means asking MythicMobs to run that skill with the
 * player as caster. Nothing about how a skill behaves is implemented here.</p>
 *
 * <p>No other class imports a MythicMobs type. Keeping the integration behind
 * one bridge means an API change upstream touches one file, and it gives every
 * cast a single place to fail safely: once a player has been allowed to use an
 * item, a bad skill ID must not throw onto the game thread.</p>
 *
 * <p>MythicMobs is a soft dependency. While it is not enabled no MythicMobs
 * class is touched: every lookup answers "unknown" and every cast is refused,
 * with one warning logged so the admin knows why skills do nothing.</p>
 */
public final class MythicSkillCaster {

    private final Logger logger;

    /**
     * Whether MythicMobs is enabled right now; checked before every call so no
     * MythicMobs class is loaded on a server without it.
     */
    private final BooleanSupplier mythicEnabled;

    /**
     * Set once the "MythicMobs is not installed" warning has been logged, so a
     * busy server does not repeat it on every right-click.
     */
    private final AtomicBoolean missingWarned = new AtomicBoolean();

    /**
     * @param logger        Logger used to report skills that could not be cast.
     * @param mythicEnabled Whether MythicMobs is enabled, asked before each call.
     */
    public MythicSkillCaster(Logger logger, BooleanSupplier mythicEnabled) {
        this.logger = Objects.requireNonNull(logger, "logger");
        this.mythicEnabled = Objects.requireNonNull(mythicEnabled, "mythicEnabled");
    }

    /**
     * Whether MythicMobs is enabled, logging once when it is not.
     * @return True when MythicMobs can be called.
     */
    private boolean mythicAvailable() {
        if (mythicEnabled.getAsBoolean()) {
            return true;
        }
        if (missingWarned.compareAndSet(false, true)) {
            logger.warning("MythicMobs is not installed or not enabled; skill items cannot be cast until it is.");
        }
        return false;
    }

    /**
     * Whether MythicMobs can currently resolve a skill ID.
     *
     * <p>Used when creating an item so an admin finds out about a typo at
     * creation time rather than the first time a player right-clicks.</p>
     *
     * @param skillCode The MythicMobs skill ID.
     * @return True when MythicMobs knows the skill.
     */
    public boolean isKnownSkill(String skillCode) {
        if (skillCode == null || skillCode.isEmpty() || !mythicAvailable()) {
            return false;
        }
        try {
            return MythicBukkit.inst().getSkillManager().getSkill(skillCode).isPresent();
        } catch (RuntimeException | LinkageError e) {
            logFailure("look up", skillCode, e);
            return false;
        }
    }

    /**
     * Casts a skill item's skill with the player as caster.
     *
     * <p>Failure is soft by design. An unknown skill ID or an exception thrown
     * inside MythicMobs is logged and reported to the caller, never propagated
     * into the listener that triggered it.</p>
     *
     * @param player The player casting the skill.
     * @param skill  The skill data read from the item.
     * @return True when MythicMobs executed the skill.
     */
    public boolean cast(Player player, SkillData skill) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(skill, "skill");
        if (!mythicAvailable()) {
            return false;
        }
        try {
            return MythicBukkit.inst().getAPIHelper().castSkill(player, skill.skillCode());
        } catch (RuntimeException | LinkageError e) {
            logFailure("cast", skill.skillCode(), e);
            return false;
        }
    }

    /**
     * Logs a MythicMobs failure without letting it reach the game thread.
     * @param action The attempted action, used in the message.
     * @param skillCode The skill ID involved.
     * @param error The failure to report.
     */
    private void logFailure(String action, String skillCode, Throwable error) {
        logger.log(Level.WARNING,
                "MythicMobs could not " + action + " the skill '" + skillCode + "'.", error);
    }
}
