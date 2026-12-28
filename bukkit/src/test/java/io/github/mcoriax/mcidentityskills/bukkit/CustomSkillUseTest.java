package io.github.mcoriax.mcidentityskills.bukkit;

import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentityskills.api.model.SkillAccessResult;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import io.github.mcoriax.mcidentityskills.bukkit.mythic.MythicSkillCaster;
import io.github.mcoriax.mcidentityskills.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;
import io.github.mcoriax.mcidentityskills.common.SkillCooldowns;
import io.github.mcoriax.mcidentityskills.common.SkillHandlers;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CustomSkillUseTest {

    private final SkillData skill = new SkillData("dash", "miner", null, null, 60);
    private final ItemStack item = mock(ItemStack.class);
    private final Player player = mock(Player.class);
    private final SkillItemCodec codec = mock(SkillItemCodec.class);
    private final MCIdentitySkillsProvider provider;
    private final SkillHandlers handlers = mock(SkillHandlers.class);
    private final MythicSkillCaster caster = mock(MythicSkillCaster.class);
    private final List<String> written = new ArrayList<>();
    private final MCIdentitySkillService service;

    CustomSkillUseTest() {
        UUID uuid = UUID.randomUUID();
        when(player.getUniqueId()).thenReturn(uuid);
        when(codec.isSkillItem(item)).thenReturn(true);
        when(codec.read(item)).thenReturn(Optional.of(skill));
        provider = mock(MCIdentitySkillsProvider.class);
        Plugin plugin = mock(Plugin.class);
        Server server = mock(Server.class);
        when(plugin.getServer()).thenReturn(server);
        when(server.getPluginManager()).thenReturn(mock(PluginManager.class));
        service = new MCIdentitySkillService(plugin, codec, provider, handlers, new SkillCooldowns(), caster,
                PluginLog.to(entry -> written.add(entry.type() + " " + entry.attributes())));
    }

    private boolean use() {
        try (MockedStatic<org.bukkit.Bukkit> bukkit = mockStatic(org.bukkit.Bukkit.class)) {
            bukkit.when(org.bukkit.Bukkit::isPrimaryThread).thenReturn(true);
            return service.tryUse(player, item);
        }
    }

    @Test
    void everyUseIsWrittenButAClickDuringTheCooldownIsNot() {
        when(provider.checkSkill(any(), any())).thenReturn(SkillAccessResult.professionMismatch("miner", "farmer"),
                SkillAccessResult.allowed("miner"));
        when(caster.cast(player, skill)).thenReturn(false, true);
        for (int i = 0; i < 4; i++) {
            use();
        }
        assertEquals(List.of("skill.used {skill=dash, result=refused}", "skill.used {skill=dash, result=failed}",
                "skill.used {skill=dash, result=done}"), written);
    }

    @Test
    void aCustomSkillRunsInsteadOfMythicMobsAndStartsTheCooldown() {
        when(provider.checkSkill(any(), any())).thenReturn(SkillAccessResult.allowed("miner"));
        when(handlers.has("dash")).thenReturn(true);
        when(handlers.cast(player.getUniqueId(), skill)).thenReturn(true);

        assertTrue(use());
        assertFalse(use(), "the cooldown applies");
        verify(handlers).cast(player.getUniqueId(), skill);
        verify(caster, never()).cast(any(), any());
    }

    @Test
    void aDeniedPlayerCastsNothing() {
        when(provider.checkSkill(any(), any())).thenReturn(SkillAccessResult.professionMismatch("miner", "farmer"));
        when(handlers.has("dash")).thenReturn(true);

        assertFalse(use());
        verify(handlers, never()).cast(any(), any());
    }

    @Test
    void anyOtherCodeGoesToMythicMobs() {
        when(provider.checkSkill(any(), any())).thenReturn(SkillAccessResult.allowed("miner"));
        when(caster.cast(player, skill)).thenReturn(true);

        assertTrue(use());
        verify(handlers, never()).cast(any(), any());
    }
}
