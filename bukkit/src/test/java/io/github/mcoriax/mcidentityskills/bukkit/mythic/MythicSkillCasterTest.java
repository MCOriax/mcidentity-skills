package io.github.mcoriax.mcidentityskills.bukkit.mythic;

import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Tests that the MythicMobs bridge degrades safely when MythicMobs is absent.
 */
class MythicSkillCasterTest {

    @Test
    @DisplayName("Without MythicMobs every cast is refused and the reason is logged once")
    void refusesCastsWithoutMythicMobs() {
        List<LogRecord> records = new ArrayList<>();
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                records.add(record);
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });
        MythicSkillCaster caster = new MythicSkillCaster(logger, () -> false);
        Player player = mock(Player.class);

        assertFalse(caster.cast(player, SkillData.of("Fireball", "mage")));
        assertFalse(caster.cast(player, SkillData.of("Fireball", "mage")));
        assertFalse(caster.isKnownSkill("Fireball"));

        assertEquals(1, records.size(), "the missing-plugin warning is logged once, not per cast");
        assertTrue(records.getFirst().getMessage().contains("MythicMobs"));
    }
}
