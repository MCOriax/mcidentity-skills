package io.github.mcoriax.mcidentityskills.bukkit.gui;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskills.bukkit.SkillEquipService;
import io.github.mcoriax.mcidentityskills.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskills.bukkit.pdc.SkillItemKeys;
import io.github.mcoriax.mcidentityskills.api.SkillAccessPolicy;
import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;
import io.github.mcoriax.mcidentityskills.common.SkillItemSeal;
import io.github.mcoriax.mcidentityskills.common.SkillCooldowns;
import io.github.mcoriax.mcidentityskills.common.SkillHandlers;
import io.github.mcoriax.mcidentityskills.common.SkillServer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

/**
 * Tests that {@link SkillMenu} never shows free slots it could not read.
 */
class SkillMenuTest {

    @Test
    @DisplayName("A failed read tells the player instead of opening an empty menu")
    void testFailedReadOpensNoMenu() {
        IMCIdentitySkillDB storage = mock(IMCIdentitySkillDB.class);
        when(storage.getEquippedSkills(any()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("down")));
        PlatformScheduler scheduler = mock(PlatformScheduler.class);
        doAnswer(call -> {
            call.getArgument(1, Runnable.class).run();
            return null;
        }).when(scheduler).runForEntity(any(), any());
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(new UUID(0, 1));

        new SkillMenu(new SkillEquipService(uuid -> Optional.of("miner"), storage,
                new SkillItemCodec(new SkillItemKeys(), new SkillItemSeal("k".repeat(32))), scheduler),
                new MCIdentitySkillsProvider(storage, mock(SkillServer.class), mock(SkillAccessPolicy.class),
                        new SkillHandlers(Logger.getAnonymousLogger()), new SkillCooldowns(),
                        new AgentAccess(new AgentsSettings(null, null), Optional::empty)),
                scheduler).open(player);

        verify(player).sendMessage(contains("could not be read"));
        verify(player, never()).openInventory(any(Inventory.class));
    }
}
