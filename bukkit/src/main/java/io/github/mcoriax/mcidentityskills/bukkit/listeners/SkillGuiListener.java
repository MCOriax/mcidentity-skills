package io.github.mcoriax.mcidentityskills.bukkit.listeners;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;
import io.github.mcoriax.mcidentityskills.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskills.bukkit.gui.SkillMenu;
import io.github.mcoriax.mcidentityskills.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityskills.bukkit.util.EquipResultMessages;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

import static io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages.CHAT;

/**
 * Handles clicks in the skill menu.
 *
 * <p>Every click is cancelled. That is what makes an equipped skill permanent:
 * a filled slot holds the real skill item, so without the cancel a player could
 * simply drag it out and unequip by hand. Cancelling first, then deciding what
 * the click meant, means no code path can accidentally hand the item back.</p>
 *
 * <p>Cancelling also protects the filler panes, which are ordinary stained
 * glass a player would otherwise walk away with a stack of.</p>
 *
 * <p>Because the cancel rules out moving an item into the menu by hand, this
 * listener is also where a player equips: clicking a slot while holding a skill
 * item in the main hand asks {@link MCIdentitySkillsProvider} to fill it. The service
 * still owns every rule — an occupied slot, the base profession, and a missing
 * profession are all refused there, not here — so the menu is a way in and never
 * a second opinion.</p>
 */
public final class SkillGuiListener implements Listener {

    /**
     * The duplicate-skill refusal worded for the menu.
     */
    private static final String DUPLICATE_MESSAGE =
            "You already have that skill equipped. A skill can only be held in one slot.";

    /**
     * Equips the held skill.
     */
    private final MCIdentitySkillsProvider provider;

    /**
     * Recognises a skill item, so an ordinary item never reaches storage.
     */
    private final SkillItemCodec codec;

    private final SkillMenu menu;

    private final PlatformScheduler scheduler;

    /**
     * @param provider     Equips the held skill.
     * @param codec        The item codec used to recognise a skill item.
     * @param menu         The skill menu, reopened after an equip.
     * @param scheduler    Reaches the thread that owns a player.
     */
    public SkillGuiListener(MCIdentitySkillsProvider provider, SkillItemCodec codec, SkillMenu menu,
                            PlatformScheduler scheduler) {
        this.provider = Objects.requireNonNull(provider, "provider");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.menu = Objects.requireNonNull(menu, "menu");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
    }

    /**
     * Cancels interaction with the skill menu and applies the click.
     *
     * @param event The inventory click.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!isSkillGui(event.getView().getTitle())) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot == SkillGuiLayout.CLOSE_SLOT) {
            player.closeInventory();
            return;
        }

        int skillSlot = SkillGuiLayout.skillSlot(slot);
        // The menu is the player's equip surface and /skill only opens it for a
        // holder of the menu node. Checked again here so a node revoked while
        // the menu is open stops the equip too.
        if (skillSlot > 0 && !player.hasPermission(Permissions.GUI)) {
            CHAT.error(player, "You do not have permission to do that.");
            return;
        }
        if (skillSlot > 0) {
            equipHeld(player, skillSlot);
        }
    }

    /**
     * Equips the skill item in the player's main hand into a menu slot.
     *
     * <p>Holding nothing relevant is not a failure: the click is how a player
     * asks what a slot is, so it answers with the slot's own rule instead.</p>
     *
     * @param player    The clicking player.
     * @param skillSlot The skill slot number that was clicked.
     */
    private void equipHeld(Player player, int skillSlot) {
        ItemStack held = player.getInventory().getItemInMainHand();
        if (!codec.isSkillItem(held)) {
            // An equipped skill is permanent, so say so plainly rather than
            // leaving the click looking like it failed.
            CHAT.info(player, "Skill slot " + skillSlot
                    + ". Hold a skill item and click an empty slot to equip it."
                    + " An equipped skill cannot be removed.");
            return;
        }

        provider.equipHeldSkill(player.getUniqueId(), skillSlot).thenAccept(result ->
                scheduler.runForEntity(player, () -> {
                    if (EquipResultMessages.send(player, skillSlot, result, DUPLICATE_MESSAGE)) {
                        menu.open(player);
                    }
                }));
    }

    /**
     * Cancels dragging across the skill menu.
     *
     * @param event The inventory drag.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (isSkillGui(event.getView().getTitle())) {
            event.setCancelled(true);
        }
    }

    /**
     * Whether an inventory title identifies the skill menu.
     *
     * @param title The inventory title.
     * @return True when this listener owns the menu.
     */
    private boolean isSkillGui(String title) {
        return SkillGuiLayout.TITLE.equals(title);
    }
}
