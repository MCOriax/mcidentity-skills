package io.github.mcoriax.mcidentityskill.bukkit.gui;

import io.github.mcoriax.mcidentityskill.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityskill.bukkit.SkillEquipService;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityskill.bukkit.util.ItemStackSerializer;
import io.github.mcoriax.mcidentityskill.bukkit.util.Messages;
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

/**
 * Renders the skill menu for the identity a player is currently wearing.
 *
 * <p>The slot layout is identical to MCIdentityRune's menu. Unlike that menu,
 * a filled slot shows the equipped item itself, because the item is what the
 * slot stores.</p>
 *
 * <p>The menu belongs to a chosen profession: an identity playing the reserved
 * base profession owns no skills, so it has no menu to open.</p>
 */
public final class OpenSkillGui {

    /**
     * Logger for items that fail to decode.
     */
    private static final Logger LOGGER = Logger.getLogger(OpenSkillGui.class.getName());

    private OpenSkillGui() {
    }

    /**
     * Builds the menu contents for an identity's equipped skills.
     *
     * @param equipped Slot number to Base64 skill item.
     * @return The rendered inventory.
     */
    public static Inventory build(Map<Integer, String> equipped) {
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
     * Reads an identity's equipped skills and shows the menu on the player's
     * thread once they arrive.
     *
     * <p>Re-read rather than patched in place: the stored rows are the truth
     * about what is equipped, and a menu built from anything else could show a
     * slot as filled that storage never accepted.</p>
     *
     * @param equipService The slot reads.
     * @param player       The viewer.
     * @param identity     The identity whose slots are shown.
     */
    public static void open(SkillEquipService equipService, Player player, ActiveIdentity identity) {
        equipService.equipped(identity.identityUuid()).thenAccept(equipped ->
                Schedulers.runForEntity(player, () -> show(player, identity, equipped)));
    }

    /**
     * Opens the menu for a player, once their equipped skills have been read.
     *
     * @param player   The player to open the menu for.
     * @param identity The identity whose skills are shown.
     * @param equipped Slot number to Base64 skill item.
     */
    public static void show(Player player, ActiveIdentity identity, Map<Integer, String> equipped) {
        if (identity == null) {
            Messages.error(player, "You must be wearing an identity to manage skills.");
            return;
        }
        // The last door into the menu: a base profession identity owns no
        // skills, so the menu never opens for one however it was reached.
        if (identity.isBaseProfession()) {
            Messages.error(player, "Your base " + ActiveIdentity.BASE_PROFESSION
                    + " identity has no skill menu. Wear an identity with a profession first.");
            return;
        }
        player.openInventory(build(equipped));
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
