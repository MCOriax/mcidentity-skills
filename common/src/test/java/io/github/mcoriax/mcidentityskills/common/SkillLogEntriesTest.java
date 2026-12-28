package io.github.mcoriax.mcidentityskills.common;

import io.github.mcengine.mclibs.api.log.LogEntry;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks which changes reach the log, and that nothing secret does. */
class SkillLogEntriesTest {

    private static final UUID PLAYER = new UUID(0, 1);

    private final List<String> written = new ArrayList<>();
    private final IMCIdentitySkillDB storage = PluginLog.to(this::write).observe(IMCIdentitySkillDB.class, fake(), SkillLogEntries::describe);
    private Object answer;

    @Test
    void changesAreWrittenAndReadsAreNot() {
        answer = EquipResult.EQUIPPED;
        storage.equipSkill(PLAYER, 1, "fire", "SECRET");
        answer = EquipResult.SLOT_OCCUPIED;
        storage.equipSkill(PLAYER, 1, "fire", "SECRET");
        answer = Map.of();
        storage.getEquippedSkills(PLAYER);

        assertEquals(String.join("\n",
            "skill.equipped player {slot=1, skill=fire, result=done}",
            "skill.equipped player {slot=1, skill=fire, result=slot_occupied}"), String.join("\n", written));
    }

    /** A storage that answers every call with {@link #answer}. */
    private IMCIdentitySkillDB fake() {
        return (IMCIdentitySkillDB) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IMCIdentitySkillDB.class},
            (proxy, method, arguments) -> method.getReturnType() == CompletableFuture.class
                ? CompletableFuture.completedFuture(answer) : answer);
    }

    private void write(LogEntry entry) {
        String player = PLAYER.equals(entry.playerId()) ? " player" : "";
        written.add(entry.type() + player + " " + entry.attributes());
    }
}
