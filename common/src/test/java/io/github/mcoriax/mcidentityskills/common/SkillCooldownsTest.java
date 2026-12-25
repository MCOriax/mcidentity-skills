package io.github.mcoriax.mcidentityskills.common;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillCooldownsTest {

    @Test
    void aRunningCooldownOutlivesADisconnect() {
        SkillCooldowns cooldowns = new SkillCooldowns();
        UUID player = UUID.randomUUID();
        cooldowns.start(player, "Dash", 60);

        cooldowns.clearExpired(player);

        assertTrue(cooldowns.remainingMillis(player, "dash") > 0);
    }
}
