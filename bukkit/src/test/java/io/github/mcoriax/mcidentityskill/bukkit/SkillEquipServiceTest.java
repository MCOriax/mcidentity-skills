package io.github.mcoriax.mcidentityskill.bukkit;

import io.github.mcoriax.mcidentityskill.api.IdentitySource;
import io.github.mcoriax.mcidentityskill.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityskill.common.MCIdentitySkillStorageProvider;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * Tests that {@link SkillEquipService} refuses the reserved base profession.
 *
 * <p>The base profession is the identity every player starts with and owns no
 * skills, so the refusal is asserted where every caller inherits it — in the
 * service rather than in the command that happens to call it today.</p>
 */
class SkillEquipServiceTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private static final UUID IDENTITY = UUID.fromString("00000000-0000-0000-0000-0000000000b2");

    /**
     * Builds a player the identity source can be asked about.
     *
     * @return The stubbed player.
     */
    private static Player player() {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(PLAYER);
        return player;
    }

    /**
     * Builds an identity source reporting one fixed identity.
     *
     * @param profession The profession code the worn identity plays.
     * @return The source under test.
     */
    private static IdentitySource wearing(String profession) {
        ActiveIdentity identity = new ActiveIdentity(IDENTITY, profession);
        return uuid -> Optional.of(identity);
    }

    @Test
    @DisplayName("The base profession cannot equip a skill, and storage is never asked")
    void testBaseProfessionCannotEquip() {
        MCIdentitySkillStorageProvider provider = mock(MCIdentitySkillStorageProvider.class);
        SkillEquipService service = new SkillEquipService(wearing("player"), provider);

        SkillEquipService.EquipResult result =
                service.equip(player(), 1, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.BASE_PROFESSION, result);
        verifyNoInteractions(provider);
    }

    @Test
    @DisplayName("The base profession is refused whatever casing MCIdentity reports it in")
    void testBaseProfessionRefusedAfterNormalization() {
        MCIdentitySkillStorageProvider provider = mock(MCIdentitySkillStorageProvider.class);
        SkillEquipService service = new SkillEquipService(wearing("  PLAYER "), provider);

        SkillEquipService.EquipResult result =
                service.equip(player(), 1, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.BASE_PROFESSION, result);
        verifyNoInteractions(provider);
    }

    @Test
    @DisplayName("An out of range slot is still refused before the identity is read")
    void testInvalidSlotRefusedFirst() {
        MCIdentitySkillStorageProvider provider = mock(MCIdentitySkillStorageProvider.class);
        SkillEquipService service = new SkillEquipService(uuid -> {
            throw new AssertionError("the identity source must not be consulted");
        }, provider);

        SkillEquipService.EquipResult result =
                service.equip(player(), 0, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.INVALID_SLOT, result);
        verifyNoInteractions(provider);
    }

    @Test
    @DisplayName("A player wearing no identity is refused before storage is touched")
    void testNoIdentityRefused() {
        MCIdentitySkillStorageProvider provider = mock(MCIdentitySkillStorageProvider.class);
        SkillEquipService service = new SkillEquipService(uuid -> Optional.empty(), provider);

        SkillEquipService.EquipResult result =
                service.equip(player(), 1, mock(ItemStack.class)).join();

        assertEquals(SkillEquipService.EquipResult.NO_IDENTITY, result);
        verifyNoInteractions(provider);
    }
}
