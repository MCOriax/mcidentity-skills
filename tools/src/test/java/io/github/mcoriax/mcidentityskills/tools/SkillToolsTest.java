package io.github.mcoriax.mcidentityskills.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Covers the answers, the fail-closed caller check, and the schemas of the AI tools.
 */
class SkillToolsTest {

    private static final UUID ONLINE = UUID.randomUUID();

    /**
     * A port with one online player wearing a two-skill loadout.
     */
    static final class FakePort implements SkillToolPort {

        @Override
        public java.util.Optional<UUID> findOnline(String nameOrUuid) {
            return java.util.Optional.empty();
        }

        @Override
        public CompletableFuture<Boolean> give(UUID playerUuid, io.github.mcoriax.mcidentityskills.api.model.SkillData skill) {
            return CompletableFuture.completedFuture(false);
        }

        @Override
        public CompletableFuture<io.github.mcoriax.mcidentityskills.api.model.EquipResult> equipHeld(UUID playerUuid, int slot) {
            return CompletableFuture.completedFuture(null);
        }
        private final AtomicInteger reads = new AtomicInteger();

        @Override
        public boolean isOnlinePlayer(UUID playerUuid) {
            return ONLINE.equals(playerUuid);
        }

        @Override
        public CompletableFuture<Loadout> loadout(UUID playerUuid) {
            reads.incrementAndGet();
            return CompletableFuture.completedFuture(new Loadout(State.READY, "miner", 10, List.of(
                    new EquippedSkill(1, "Skill Slot 1", "quarry_sense", "Quarry Sense", "miner", 30, 4_200L),
                    new EquippedSkill(10, "Ultimate Slot", "cave_in", null, "miner", 0, 0L))));
        }
    }

    @Test
    void equippedToolListsTheLoadout() {
        FakePort port = new FakePort();
        String result = new GetMyEquippedSkillsTool(port)
                .execute(Map.of(), ToolCaller.player(ONLINE)).join();
        assertTrue(result.contains("Quarry Sense"), result);
        assertTrue(result.contains("Ultimate Slot"), result);
        assertTrue(result.contains("2 of 10"), result);
        assertEquals(1, port.reads.get());
    }

    @Test
    void toolsRejectEveryCallerThatIsNotAnOnlinePlayer() {
        FakePort port = new FakePort();
        for (AgentTool tool : List.of(new GetMyEquippedSkillsTool(port), new GetMySkillCooldownsTool(port))) {
            List<ToolCaller> refused = Arrays.asList(
                    new ToolCaller("server", ONLINE.toString()),
                    new ToolCaller("player", UUID.randomUUID().toString()),
                    new ToolCaller("player", "not-a-uuid"),
                    new ToolCaller(null, null),
                    null);
            for (ToolCaller caller : refused) {
                String result = tool.execute(Map.of(), caller).join();
                assertTrue(result.startsWith("Error:") && result.contains("only available to an in-game player"),
                        tool.getName() + " accepted " + caller + ": " + result);
            }
        }
        assertEquals(0, port.reads.get(), "a refused caller must never reach the port");
    }

    @Test
    void cooldownToolReportsRemainingTime() {
        String result = new GetMySkillCooldownsTool(new FakePort())
                .execute(Map.of(), ToolCaller.player(ONLINE)).join();
        assertTrue(result.contains("ready in 4.2s"), result);
        assertTrue(result.contains("MythicMobs controls"), result);
        assertTrue(result.contains("Skills cooling down: 1."), result);
    }

    @Test
    void emptyStatesAreExplainedNotReportedAsNoSkills() {
        SkillToolPort.Loadout unavailable = SkillToolPort.Loadout.empty(SkillToolPort.State.UNAVAILABLE, null, 10);
        assertTrue(new GetMyEquippedSkillsTool(new FakePort()).format(unavailable).startsWith("Error:"));
        SkillToolPort.Loadout base = SkillToolPort.Loadout.empty(SkillToolPort.State.BASE_PROFESSION, "player", 10);
        assertTrue(new GetMySkillCooldownsTool(new FakePort()).format(base).contains("base profession"));
    }

    @Test
    void failingPortBecomesAnErrorString() {
        SkillToolPort broken = new SkillToolPort() {

        @Override
        public java.util.Optional<UUID> findOnline(String nameOrUuid) {
            return java.util.Optional.empty();
        }

        @Override
        public CompletableFuture<Boolean> give(UUID playerUuid, io.github.mcoriax.mcidentityskills.api.model.SkillData skill) {
            return CompletableFuture.completedFuture(false);
        }

        @Override
        public CompletableFuture<io.github.mcoriax.mcidentityskills.api.model.EquipResult> equipHeld(UUID playerUuid, int slot) {
            return CompletableFuture.completedFuture(null);
        }
            @Override
            public boolean isOnlinePlayer(UUID playerUuid) {
                return true;
            }

            @Override
            public CompletableFuture<Loadout> loadout(UUID playerUuid) {
                return CompletableFuture.failedFuture(new IllegalStateException("storage down"));
            }
        };
        String result = new GetMyEquippedSkillsTool(broken)
                .execute(Map.of(), ToolCaller.player(ONLINE)).join();
        assertTrue(result.startsWith("Error:") && result.contains("storage down"), result);
    }

    @Test
    void schemasAreObjectSchemasWithNoArguments() {
        for (AgentTool tool : List.of(new GetMyEquippedSkillsTool(new FakePort()),
                new GetMySkillCooldownsTool(new FakePort()))) {
            String schema = tool.getParametersJsonSchema().replaceAll("\\s", "");
            assertEquals("{\"type\":\"object\",\"properties\":{},\"required\":[]}", schema, tool.getName());
            assertTrue(tool.getName().matches("[a-z]+(_[a-z]+)*"), tool.getName());
        }
    }
}
