package io.github.mcoriax.mcidentityskills.bukkit.util;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

/**
 * Serialises a skill item to Base64 and back.
 *
 * <p>An equipped slot stores the item itself rather than a reference into a
 * registry, so the whole {@link ItemStack} — including the persistent data
 * container carrying the skill code, profession, and cooldown — has to survive
 * a round trip through the database.</p>
 *
 * <p>Bukkit's own object streams are used rather than a hand-rolled format, so
 * the encoding tracks whatever the server version stores on an item and no
 * field can be quietly dropped. The JDK's own Base64 codec wraps them, so the
 * plugin carries no extra dependency for this.</p>
 */
public final class ItemStackSerializer {

    private ItemStackSerializer() {
    }

    /**
     * Encodes an item to Base64.
     *
     * @param item The item to encode.
     * @return The Base64 payload.
     * @throws IOException If the item could not be written.
     */
    public static String serialize(ItemStack item) throws IOException {
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             BukkitObjectOutputStream out = new BukkitObjectOutputStream(bytes)) {
            out.writeObject(item);
            return Base64.getEncoder().encodeToString(bytes.toByteArray());
        }
    }

    /**
     * Decodes an item from Base64.
     *
     * @param base64 The Base64 payload.
     * @return The decoded item.
     * @throws IOException            If the payload could not be read.
     * @throws ClassNotFoundException If the payload names an unknown type.
     */
    public static ItemStack deserialize(String base64) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bytes = new ByteArrayInputStream(Base64.getDecoder().decode(base64));
             BukkitObjectInputStream in = new BukkitObjectInputStream(bytes)) {
            return (ItemStack) in.readObject();
        }
    }
}
