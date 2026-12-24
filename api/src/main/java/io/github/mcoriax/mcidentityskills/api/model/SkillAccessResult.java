package io.github.mcoriax.mcidentityskills.api.model;

import java.util.Optional;

/**
 * The result of a skill item access check, including why it was denied.
 *
 * <p>Callers need the reason to tell the player something useful — which
 * profession the item wants and which one they are currently playing — so the
 * check reports an outcome rather than a bare boolean.</p>
 *
 * @param access             The outcome of the check.
 * @param requiredProfession The profession stored on the item; null when the
 *                           item carried no usable profession.
 * @param activeProfession   The player's active profession; null when they have
 *                           no worn profession.
 */
public record SkillAccessResult(SkillAccess access, String requiredProfession, String activeProfession) {

    /**
     * Whether the checked action may proceed.
     * @return True only when the access outcome is allowed.
     */
    public boolean isAllowed() {
        return access.isAllowed();
    }

    /**
     * The profession the item requires.
     * @return An Optional containing the required profession, or empty when the
     *         item carried none.
     */
    public Optional<String> requiredProfessionOptional() {
        return Optional.ofNullable(requiredProfession);
    }

    /**
     * The profession the player is currently playing.
     * @return An Optional containing the active profession, or empty when the
     *         player has no worn profession.
     */
    public Optional<String> activeProfessionOptional() {
        return Optional.ofNullable(activeProfession);
    }

    /**
     * Creates an allowing result.
     * @param profession The profession shared by the item and the player.
     * @return The result.
     */
    public static SkillAccessResult allowed(String profession) {
        return new SkillAccessResult(SkillAccess.ALLOWED, profession, profession);
    }

    /**
     * Creates the result for an ordinary item that carries no skill data.
     * @return The result.
     */
    public static SkillAccessResult notASkillItem() {
        return new SkillAccessResult(SkillAccess.NOT_A_SKILL_ITEM, null, null);
    }

    /**
     * Creates the result for an item whose skill data is incomplete or unusable.
     * @return The result.
     */
    public static SkillAccessResult malformed() {
        return new SkillAccessResult(SkillAccess.MALFORMED_SKILL_ITEM, null, null);
    }

    /**
     * Creates the result for a player with no worn profession.
     * @param requiredProfession The profession the item requires.
     * @return The result.
     */
    public static SkillAccessResult noActiveProfession(String requiredProfession) {
        return new SkillAccessResult(SkillAccess.NO_ACTIVE_PROFESSION, requiredProfession, null);
    }

    /**
     * Creates the result for a player playing the wrong profession.
     * @param requiredProfession The profession the item requires.
     * @param activeProfession The profession the player is currently playing.
     * @return The result.
     */
    public static SkillAccessResult professionMismatch(String requiredProfession, String activeProfession) {
        return new SkillAccessResult(SkillAccess.PROFESSION_MISMATCH, requiredProfession, activeProfession);
    }

    /**
     * Creates the result for a player wearing the reserved base profession,
     * which owns no skills whatever the item asks for.
     *
     * @param requiredProfession The profession the item requires.
     * @return The result.
     */
    public static SkillAccessResult baseProfession(String requiredProfession) {
        return new SkillAccessResult(
                SkillAccess.BASE_PROFESSION, requiredProfession, ActiveProfession.BASE_PROFESSION);
    }
}
