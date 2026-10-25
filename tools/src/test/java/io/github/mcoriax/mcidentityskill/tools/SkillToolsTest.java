package io.github.mcoriax.mcidentityskill.tools;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Covers the adapter mapping, the fail-closed caller check, and the schemas,
 * using stand-ins for MCAgents' {@code AITool} and {@code AIAccount}.
 */
class SkillToolsTest {

    /**
     * Same method names and shapes as MCAgents' {@code AITool}.
     */
    public interface FakeAITool {
        String getName();

        String getDescription();

        String getParametersJsonSchema();

        List<String> getCategories();

        CompletableFuture<String> execute(Map<String, Object> arguments, FakeAccount account);
    }

    /**
     * Same accessors as MCAgents' {@code AIAccount}.
     *
     * @param accountType The caller type.
     * @param accountUuid The caller UUID.
     */
    public record FakeAccount(String accountType, String accountUuid) {
    }

    private static final UUID ONLINE = UUID.randomUUID();

    /**
     * A port with one online player wearing a two-skill loadout.
     */
    private static final class FakePort implements SkillToolPort {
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
    void adapterForwardsTheContract() {
        FakePort port = new FakePort();
        PluginTool tool = new GetMyEquippedSkillsTool(port);
        FakeAITool proxy = (FakeAITool) MCAgentsToolAdapter.adapt(FakeAITool.class, tool);

        assertEquals("get_my_equipped_skills", proxy.getName());
        assertEquals(tool.getDescription(), proxy.getDescription());
        assertEquals(tool.getCategories(), proxy.getCategories());
        assertEquals(tool.getParametersJsonSchema(), proxy.getParametersJsonSchema());
        // Proxy identity: equal to itself, never to another proxy of the same tool.
        Object self = proxy;
        Object other = MCAgentsToolAdapter.adapt(FakeAITool.class, tool);
        assertTrue(proxy.equals(self));
        assertFalse(proxy.equals(other));
        assertEquals(System.identityHashCode(proxy), proxy.hashCode());
        assertTrue(proxy.toString().contains("get_my_equipped_skills"));

        String result = proxy.execute(Map.of(), new FakeAccount("player", ONLINE.toString())).join();
        assertTrue(result.contains("Quarry Sense"), result);
        assertTrue(result.contains("Ultimate Slot"), result);
        assertTrue(result.contains("2 of 10"), result);
        assertEquals(1, port.reads.get());
    }

    @Test
    void toolsRejectEveryCallerThatIsNotAnOnlinePlayer() {
        FakePort port = new FakePort();
        for (PluginTool tool : List.of(new GetMyEquippedSkillsTool(port), new GetMySkillCooldownsTool(port))) {
            FakeAITool proxy = (FakeAITool) MCAgentsToolAdapter.adapt(FakeAITool.class, tool);
            List<FakeAccount> refused = java.util.Arrays.asList(
                    new FakeAccount("server", ONLINE.toString()),
                    new FakeAccount("player", UUID.randomUUID().toString()),
                    new FakeAccount("player", "not-a-uuid"),
                    new FakeAccount(null, null),
                    null);
            for (FakeAccount account : refused) {
                String result = proxy.execute(Map.of(), account).join();
                assertTrue(result.startsWith("Error:") && result.contains("only available to an in-game player"),
                        tool.getName() + " accepted " + account + ": " + result);
            }
        }
        assertEquals(0, port.reads.get(), "a refused caller must never reach the port");
    }

    @Test
    void cooldownToolReportsRemainingTime() {
        String result = new GetMySkillCooldownsTool(new FakePort())
                .execute(Map.of(), new ToolCaller("player", ONLINE.toString())).join();
        assertTrue(result.contains("ready in 4.2s"), result);
        assertTrue(result.contains("MythicMobs controls"), result);
        assertTrue(result.contains("Skills cooling down: 1."), result);
    }

    @Test
    void emptyStatesAreExplainedNotReportedAsNoSkills() {
        SkillToolPort.Loadout unavailable = SkillToolPort.Loadout.empty(SkillToolPort.State.UNAVAILABLE, null, 10);
        assertTrue(GetMyEquippedSkillsTool.format(unavailable).startsWith("Error:"));
        SkillToolPort.Loadout base = SkillToolPort.Loadout.empty(SkillToolPort.State.BASE_PROFESSION, "player", 10);
        assertTrue(GetMySkillCooldownsTool.format(base).contains("base profession"));
    }

    @Test
    void failingPortBecomesAnErrorString() {
        SkillToolPort broken = new SkillToolPort() {
            @Override
            public boolean isOnlinePlayer(UUID playerUuid) {
                return true;
            }

            @Override
            public CompletableFuture<Loadout> loadout(UUID playerUuid) {
                return CompletableFuture.failedFuture(new IllegalStateException("storage down"));
            }
        };
        FakeAITool proxy = (FakeAITool) MCAgentsToolAdapter.adapt(FakeAITool.class, new GetMyEquippedSkillsTool(broken));
        String result = proxy.execute(Map.of(), new FakeAccount("player", ONLINE.toString())).join();
        assertTrue(result.startsWith("Error:") && result.contains("storage down"), result);
    }

    @Test
    void schemasAreObjectSchemasWithNoArguments() {
        for (PluginTool tool : List.of(new GetMyEquippedSkillsTool(new FakePort()),
                new GetMySkillCooldownsTool(new FakePort()))) {
            String schema = tool.getParametersJsonSchema().replaceAll("\\s", "");
            assertEquals("{\"type\":\"object\",\"properties\":{},\"required\":[]}", schema, tool.getName());
            assertTrue(tool.getName().matches("[a-z]+(_[a-z]+)*"), tool.getName());
        }
    }
}
