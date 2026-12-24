package io.github.mcoriax.mcidentityskills.common;

import io.github.mcoriax.mcidentityskills.api.IdentitySkill;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillHandlersTest {

    private static final UUID CASTER = UUID.randomUUID();

    private final SkillHandlers handlers = new SkillHandlers(Logger.getAnonymousLogger());

    private static IdentitySkill skill(String id, java.util.function.BiPredicate<UUID, SkillData> cast) {
        return new IdentitySkill() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public boolean cast(UUID casterUuid, SkillData data) {
                return cast.test(casterUuid, data);
            }
        };
    }

    @Test
    void castsTheHandlerOfTheCodeIgnoringCase() {
        List<UUID> casters = new ArrayList<>();
        assertTrue(handlers.register(skill(" Dash ", (uuid, data) -> casters.add(uuid))));
        assertFalse(handlers.register(skill("dash", (uuid, data) -> false)), "the first one is kept");

        assertTrue(handlers.has("DASH"));
        assertTrue(handlers.cast(CASTER, SkillData.of("dash", "miner")));
        assertEquals(List.of(CASTER), casters);

        assertTrue(handlers.unregister("Dash"));
        assertFalse(handlers.has("dash"));
        assertFalse(handlers.cast(CASTER, SkillData.of("dash", "miner")));
    }

    @Test
    void aFailingHandlerDoesNotReachTheCaller() {
        handlers.register(skill("boom", (uuid, data) -> {
            throw new IllegalStateException("boom");
        }));
        handlers.register(skill("gone", (uuid, data) -> {
            throw new NoClassDefFoundError("gone");
        }));

        assertFalse(handlers.cast(CASTER, SkillData.of("boom", "miner")));
        assertFalse(handlers.cast(CASTER, SkillData.of("gone", "miner")));
    }

    @Test
    void aBlankIdIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> handlers.register(skill("  ", (uuid, data) -> true)));
    }

    @Test
    void cooldownsIgnoreCase() {
        SkillCooldowns cooldowns = new SkillCooldowns();
        cooldowns.start(CASTER, "Dash", 60);
        assertTrue(cooldowns.remainingMillis(CASTER, "dash") > 0);
    }
}
