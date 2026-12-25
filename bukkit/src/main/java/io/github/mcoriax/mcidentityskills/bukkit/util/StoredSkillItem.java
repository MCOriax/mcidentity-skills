package io.github.mcoriax.mcidentityskills.bukkit.util;

import io.github.mcengine.mclibs.bukkit.item.StoredItems;
import org.bukkit.inventory.ItemStack;

/**
 * The text a slot stores: one whole skill item, in the format of {@link StoredItems}.
 */
public final class StoredSkillItem {

    private StoredSkillItem() {
    }

    /**
     * @param item the item
     * @return the text to store
     * @throws IllegalStateException when the item can't be written
     */
    public static String encode(ItemStack item) {
        return StoredItems.encode(new ItemStack[] {item});
    }

    /**
     * @param payload what {@link #encode} answered
     * @return the item
     * @throws IllegalStateException when the text holds no item
     */
    public static ItemStack decode(String payload) {
        ItemStack[] items = StoredItems.decode(payload, 1);
        if (items.length == 0 || items[0] == null) {
            throw new IllegalStateException("The slot holds no item");
        }
        return items[0];
    }
}
