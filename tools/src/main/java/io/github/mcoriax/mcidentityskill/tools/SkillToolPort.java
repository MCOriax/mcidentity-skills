package io.github.mcoriax.mcidentityskill.tools;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * What the skill tools need from the running plugin, in plain data.
 *
 * <p>The bukkit module implements it against the live services, keeping every
 * platform type and every threading concern on that side. All reads are of the
 * given player's own data, keyed by the identity they are wearing.</p>
 */
public interface SkillToolPort {

    /**
     * Whether a player with this UUID is online on this server right now.
     *
     * @param playerUuid The player's own UUID.
     * @return True when the player is online.
     */
    boolean isOnlinePlayer(UUID playerUuid);

    /**
     * Reads the skills equipped on the identity a player is wearing.
     *
     * @param playerUuid The player's own UUID.
     * @return A future completing with the loadout; it never completes
     *         exceptionally for an ordinary failure, it reports
     *         {@link State#UNAVAILABLE} instead.
     */
    CompletableFuture<Loadout> loadout(UUID playerUuid);

    /**
     * Why a loadout does or does not carry skills.
     */
    enum State {
        /** The identity was read; its equipped skills are listed. */
        READY,
        /** The player is not wearing an identity. */
        NO_IDENTITY,
        /** The worn identity plays the base profession, which owns no skills. */
        BASE_PROFESSION,
        /** Equipped skills could not be read right now. */
        UNAVAILABLE
    }

    /**
     * A player's equipped skills for their active identity.
     *
     * @param state          Whether the skills could be read.
     * @param professionCode The active identity's profession code; null unless
     *                       an identity is worn.
     * @param slotCount      How many skill slots an identity has.
     * @param skills         The filled slots, in slot order; empty unless
     *                       {@link State#READY}.
     */
    record Loadout(State state, String professionCode, int slotCount, List<EquippedSkill> skills) {

        /**
         * Copies the skills so the loadout cannot change after it is built.
         */
        public Loadout {
            Objects.requireNonNull(state, "state");
            skills = skills == null ? List.of() : List.copyOf(skills);
        }

        /**
         * A loadout carrying no skills.
         *
         * @param state          Why there are none.
         * @param professionCode The profession code, when known.
         * @param slotCount      How many skill slots an identity has.
         * @return The loadout.
         */
        public static Loadout empty(State state, String professionCode, int slotCount) {
            return new Loadout(state, professionCode, slotCount, List.of());
        }
    }

    /**
     * One filled skill slot.
     *
     * @param slot                   The skill slot number, starting at 1.
     * @param slotLabel              The slot's label, for example {@code Ultimate Slot}.
     * @param skillCode              The MythicMobs skill ID; null when the stored
     *                               item could not be read.
     * @param displayName            The name shown to players; null when none.
     * @param profession             The profession allowed to use the skill; null
     *                               when unreadable.
     * @param cooldownSeconds        The item's own re-use guard, 0 for none.
     * @param cooldownRemainingMillis Time left before the player may use it again.
     */
    record EquippedSkill(int slot, String slotLabel, String skillCode, String displayName,
                         String profession, int cooldownSeconds, long cooldownRemainingMillis) {

        /**
         * Whether the stored item could be decoded.
         *
         * @return True when a skill code was read.
         */
        public boolean readable() {
            return skillCode != null;
        }
    }
}
