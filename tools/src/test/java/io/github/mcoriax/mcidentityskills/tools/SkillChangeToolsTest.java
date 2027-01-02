package io.github.mcoriax.mcidentityskills.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillChangeToolsTest {

    private SkillData given;

    private final SkillToolPort port = new SkillToolPort() {
        @Override
        public boolean isOnlinePlayer(UUID playerUuid) {
            return false;
        }

        @Override
        public CompletableFuture<Loadout> loadout(UUID playerUuid) {
            return null;
        }

        @Override
        public Optional<UUID> findOnline(String nameOrUuid) {
            return "Alex".equals(nameOrUuid) ? Optional.of(new UUID(0, 1)) : Optional.empty();
        }

        @Override
        public CompletableFuture<Boolean> give(UUID playerUuid, SkillData skill) {
            given = skill;
            return CompletableFuture.completedFuture(true);
        }

        @Override
        public CompletableFuture<EquipResult> equipHeld(UUID playerUuid, int slot) {
            throw new AssertionError("the server holds no item");
        }
    };

    @Test
    void theServerGivesASkillItemByName() {
        List<AgentTool> tools = SkillChangeTools.all(port);
        AgentTool give = tools.get(0);
        assertTrue(give.needsConfirmation());
        assertTrue(give.getCategories().contains(AgentTool.REWARD_CATEGORY));
        give.execute(Map.of("player", "Alex", "skill", "dash", "profession", "rogue", "cooldown", 5.0),
                ToolCaller.SERVER).join();
        assertEquals(new SkillData("dash", "rogue", null, null, 5), given);
        assertEquals("Error: missing profession",
                give.execute(Map.of("player", "Alex", "skill", "dash"), ToolCaller.SERVER).join());
        assertTrue(tools.get(1).execute(Map.of("slot", 1), ToolCaller.SERVER).join().startsWith("Error"));
    }
}
