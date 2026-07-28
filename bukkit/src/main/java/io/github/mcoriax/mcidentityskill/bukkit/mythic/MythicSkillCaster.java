package io.github.mcoriax.mcidentityskill.bukkit.mythic;

import io.github.mcoriax.mcidentityskill.api.model.SkillData;
import io.lumine.mythic.bukkit.MythicBukkit;
import org.bukkit.entity.Player;

import java.util.Objects;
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
 */
public final class MythicSkillCaster {

    private final Logger logger;

    /**
     * @param logger Logger used to report skills that could not be cast.
     */
    public MythicSkillCaster(Logger logger) {
        this.logger = Objects.requireNonNull(logger, "logger");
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
        if (skillCode == null || skillCode.isEmpty()) {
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
