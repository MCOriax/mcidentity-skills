package io.github.mcoriax.mcidentityskill.bukkit.listeners;

import io.github.mcoriax.mcidentityskill.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityskill.bukkit.SkillEquipService;
import io.github.mcoriax.mcidentityskill.bukkit.gui.OpenSkillGui;
import io.github.mcoriax.mcidentityskill.bukkit.gui.SkillGuiLayout;
import io.github.mcoriax.mcidentityskill.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskill.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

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
 * item in the main hand asks {@link SkillEquipService} to fill it. The service
 * still owns every rule — an occupied slot, the base profession, and a missing
 * identity are all refused there, not here — so the menu is a way in and never
 * a second opinion.</p>
 */
public final class SkillGuiListener implements Listener {

    /**
     * Equip rules and slot reads.
     */
    private final SkillEquipService equipService;

    /**
     * Recognises a skill item, so an ordinary item never reaches storage.
     */
    private final SkillItemCodec codec;

    /**
     * @param equipService The equip rules and slot reads.
     * @param codec        The item codec used to recognise a skill item.
     */
    public SkillGuiListener(SkillEquipService equipService, SkillItemCodec codec) {
        this.equipService = Objects.requireNonNull(equipService, "equipService");
        this.codec = Objects.requireNonNull(codec, "codec");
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
            Messages.error(player, "You do not have permission to do that.");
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
            Messages.info(player, "Skill slot " + skillSlot
                    + ". Hold a skill item and click an empty slot to equip it."
                    + " An equipped skill cannot be removed.");
            return;
        }

        equipService.equip(player, skillSlot, held).thenAccept(result ->
                Schedulers.runForEntity(player, () -> {
                    switch (result) {
                        case EQUIPPED -> {
                            held.setAmount(held.getAmount() - 1);
                            Messages.info(player, "Skill equipped into slot " + skillSlot
                                    + ". Equipped skills are permanent.");
                            reopen(player);
                        }
                        case SLOT_OCCUPIED -> Messages.error(player, "Slot " + skillSlot
                                + " already holds a skill, and equipped skills cannot be removed.");
                        case DUPLICATE_SKILL -> Messages.error(player,
                                "You already have that skill equipped. A skill can only be"
                                        + " held in one slot.");
                        case INVALID_SLOT -> Messages.error(player,
                                "Slot must be between 1 and " + SkillGuiLayout.slotCount() + ".");
                        case NO_IDENTITY -> Messages.error(player,
                                "You must be wearing an identity to equip a skill.");
                        case BASE_PROFESSION -> Messages.error(player,
                                "Your base " + ActiveIdentity.BASE_PROFESSION
                                        + " identity cannot equip skills."
                                        + " Wear an identity with a profession first.");
                        case UNREADABLE_ITEM -> Messages.error(player,
                                "That item could not be stored.");
                    }
                }));
    }

    /**
     * Redraws the menu so the slot just filled shows its skill.
     *
     * <p>Re-read rather than patched in place: the stored rows are the truth
     * about what is equipped, and a menu built from anything else could show a
     * slot as filled that storage never accepted.</p>
     *
     * @param player The player whose menu is open.
     */
    private void reopen(Player player) {
        ActiveIdentity identity = equipService.activeIdentity(player).orElse(null);
        if (identity == null) {
            return;
        }
        equipService.equipped(identity.identityUuid()).thenAccept(equipped ->
                Schedulers.runForEntity(player, () ->
                        OpenSkillGui.show(player, identity, equipped)));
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
