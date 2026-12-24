package io.github.mcoriax.mcidentityskills.bukkit.gui;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskills.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityskills.bukkit.SkillEquipService;
import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;
import io.github.mcoriax.mcidentityskills.bukkit.util.ItemStackSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages.CHAT;

/**
 * The skill menu of a player.
 *
 * <p>The slot layout is identical to MCIdentityRune's menu. Unlike that menu,
 * a filled slot shows the equipped item itself, because the item is what the
 * slot stores.</p>
 *
 * <p>The reserved base profession owns no skills, so a player wearing it has no
 * menu to open.</p>
 */
public final class SkillMenu {

    /**
     * Logger for items that fail to decode.
     */
    private static final Logger LOGGER = Logger.getLogger(SkillMenu.class.getName());

    private final SkillEquipService equipService;

    private final MCIdentitySkillsProvider provider;

    private final PlatformScheduler scheduler;

    /**
     * Creates the menu.
     *
     * @param equipService Reads the worn profession and the equipped slots.
     * @param provider     Reads the equipped items.
     * @param scheduler    Reaches the thread that owns a player.
     */
    public SkillMenu(SkillEquipService equipService, MCIdentitySkillsProvider provider,
                     PlatformScheduler scheduler) {
        this.equipService = equipService;
        this.provider = provider;
        this.scheduler = scheduler;
    }

    /**
     * Builds the menu contents for a player's equipped skills.
     *
     * @param equipped Slot number to Base64 skill item.
     * @return The rendered inventory.
     */
    private static Inventory build(Map<Integer, String> equipped) {
        Inventory gui = Bukkit.createInventory(null, SkillGuiLayout.SIZE, SkillGuiLayout.TITLE);

        ItemStack filler = pane(Material.BLACK_STAINED_GLASS_PANE, "");
        for (int i = 0; i < SkillGuiLayout.SIZE; i++) {
            gui.setItem(i, filler);
        }

        for (int skillSlot = 1; skillSlot <= SkillGuiLayout.slotCount(); skillSlot++) {
            String payload = equipped.get(skillSlot);
            ItemStack item;
            if (payload == null) {
                item = pane(Material.RED_STAINED_GLASS_PANE,
                        ChatColor.RED + SkillGuiLayout.label(skillSlot));
            } else {
                item = decode(payload, skillSlot);
            }
            gui.setItem(SkillGuiLayout.inventorySlot(skillSlot), item);
        }

        gui.setItem(SkillGuiLayout.CLOSE_SLOT, pane(Material.BARRIER, ChatColor.RED + "Close"));
        return gui;
    }

    /**
     * Opens the menu, or tells the player why they have none.
     *
     * <p>The slots are read again every time: the stored rows are the truth, so the
     * menu can never show something the storage does not hold.</p>
     *
     * @param player The player. Must be called on the thread that owns them.
     */
    public void open(Player player) {
        ActiveProfession worn = equipService.activeProfession(player).orElse(null);
        if (worn == null) {
            CHAT.error(player, "You must be wearing a profession to manage skills.");
            return;
        }
        if (worn.isBaseProfession()) {
            CHAT.error(player, "Your base " + ActiveProfession.BASE_PROFESSION
                    + " profession has no skill menu. Wear another profession first.");
            return;
        }
        provider.getEquippedItems(worn.playerUuid()).whenComplete((equipped, error) ->
                scheduler.runForEntity(player, () -> {
                    if (error == null) {
                        player.openInventory(build(equipped));
                        return;
                    }
                    // An empty menu would claim that every slot is free.
                    LOGGER.log(Level.WARNING, "Equipped skills could not be read for the menu", error);
                    CHAT.error(player, "Your equipped skills could not be read. Try again later.");
                }));
    }

    /**
     * Decodes a stored slot payload, falling back to a visible marker rather
     * than an empty slot when the item cannot be read.
     *
     * <p>Showing a hole would suggest the slot is free and invite a player to
     * equip over data that is still there.</p>
     *
     * @param payload   The Base64 skill item.
     * @param skillSlot The slot the payload came from, for the log message.
     * @return The decoded item, or a marker describing the failure.
     */
    private static ItemStack decode(String payload, int skillSlot) {
        try {
            return ItemStackSerializer.deserialize(payload);
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            LOGGER.log(Level.WARNING, "Equipped skill in slot " + skillSlot
                    + " could not be decoded", e);
            return pane(Material.YELLOW_STAINED_GLASS_PANE,
                    ChatColor.YELLOW + "Unreadable skill" + ChatColor.GRAY + " (slot " + skillSlot + ")");
        }
    }

    /**
     * Builds a named menu item.
     *
     * @param material The material to use.
     * @param name     The display name.
     * @return The item.
     */
    private static ItemStack pane(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }
}
