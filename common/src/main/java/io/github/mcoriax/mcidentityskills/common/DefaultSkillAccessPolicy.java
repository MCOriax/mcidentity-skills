package io.github.mcoriax.mcidentityskills.common;

import io.github.mcoriax.mcidentityskills.api.ProfessionSource;
import io.github.mcoriax.mcidentityskills.api.SkillAccessPolicy;
import io.github.mcoriax.mcidentityskills.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityskills.api.model.SkillAccessResult;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * The profession restriction, and the only place it is decided.
 *
 * <p>A player may equip or use a skill item only while the profession of their
 * currently worn MCIdentityProfessions profession matches the profession stored in the
 * item's persistent data container. Listeners and commands ask this policy and
 * apply the answer; none of them re-implement the comparison.</p>
 *
 * <p>The reserved base profession is the one profession that never matches. It
 * owns no skills, so wearing it denies every skill item — including one stamped
 * with the base profession itself.</p>
 *
 * <p>The policy fails closed. A malformed item, an unreadable profession, or any
 * other gap in what can be proven denies the action — a missing profession is
 * never read as "anyone may use this".</p>
 */
public final class DefaultSkillAccessPolicy implements SkillAccessPolicy {

    private final ProfessionSource professionSource;

    /**
     * @param professionSource Supplies the player's active profession; in
     *                         production this is bound to the live MCIdentityProfessions
     *                         plugin.
     */
    public DefaultSkillAccessPolicy(ProfessionSource professionSource) {
        this.professionSource = Objects.requireNonNull(professionSource, "professionSource");
    }

    @Override
    public SkillAccessResult evaluate(UUID playerUuid, SkillData skill) {
        // A null skill means the item carried this plugin's keys but could not
        // be parsed into usable data. It is denied, not ignored.
        if (skill == null) {
            return SkillAccessResult.malformed();
        }

        String required = ProfessionMatcher.normalize(skill.profession());
        if (required == null) {
            return SkillAccessResult.malformed();
        }

        if (playerUuid == null) {
            return SkillAccessResult.noActiveProfession(required);
        }

        Optional<String> active = professionSource.activeProfession(playerUuid);
        if (active.isEmpty()) {
            return SkillAccessResult.noActiveProfession(required);
        }

        String normalizedActive = ProfessionMatcher.normalize(active.get());
        if (normalizedActive == null) {
            return SkillAccessResult.noActiveProfession(required);
        }

        // The base profession owns no skills, so it is answered before the
        // comparison rather than by it: an item stamped `player` would
        // otherwise match and hand skills to the player every player starts
        // with.
        if (ActiveProfession.BASE_PROFESSION.equals(normalizedActive)) {
            return SkillAccessResult.baseProfession(required);
        }

        if (!ProfessionMatcher.matches(required, normalizedActive)) {
            return SkillAccessResult.professionMismatch(required, normalizedActive);
        }

        return SkillAccessResult.allowed(required);
    }
}
