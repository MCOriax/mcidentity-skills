package io.github.mcoriax.mcidentityskills.common;

import io.github.mcoriax.mcidentityskills.api.IdentitySkill;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The custom skills other plugins registered, by id. A failing one is logged
 * and never reaches the caller.
 */
public final class SkillHandlers {

    private final Map<String, IdentitySkill> skills = new ConcurrentHashMap<>();
    private final Logger logger;

    public SkillHandlers(Logger logger) {
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    boolean register(IdentitySkill skill) {
        String id = key(skill.id());
        if (id.isEmpty()) {
            throw new IllegalArgumentException("A skill id must not be blank");
        }
        return skills.putIfAbsent(id, skill) == null;
    }

    boolean unregister(String id) {
        return skills.remove(key(id)) != null;
    }

    /** @return true when a custom skill has this id */
    public boolean has(String id) {
        return skills.containsKey(key(id));
    }

    /** @return true when the custom skill of the item's code cast it */
    public boolean cast(UUID casterUuid, SkillData data) {
        IdentitySkill skill = skills.get(key(data.skillCode()));
        if (skill == null) {
            return false;
        }
        try {
            return skill.cast(casterUuid, data);
        } catch (Throwable error) {
            // Another plugin's code: nothing it throws may reach the listener.
            logger.log(Level.WARNING, "The custom skill '" + data.skillCode() + "' failed", error);
            return false;
        }
    }

    private static String key(String id) {
        return id == null ? "" : id.trim().toLowerCase(Locale.ROOT);
    }
}
