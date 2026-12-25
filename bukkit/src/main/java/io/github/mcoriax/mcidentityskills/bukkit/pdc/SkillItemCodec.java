package io.github.mcoriax.mcidentityskills.bukkit.pdc;

import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import io.github.mcoriax.mcidentityskills.common.ProfessionMatcher;
import io.github.mcoriax.mcidentityskills.common.SkillItemSeal;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Objects;
import java.util.Optional;

/**
 * Reads and writes skill data on an {@link ItemStack}'s persistent data
 * container.
 *
 * <p>This is the plugin's entire storage layer. There is no database, no schema,
 * and no table of skills: an item is a skill item exactly when its persistent
 * data container says so, and the data travels with the item when it is traded,
 * dropped, or stored.</p>
 *
 * <p>Item data is untrusted input — anyone with NBT access can author it — so
 * reads are defensive. A value of the wrong type, an out-of-range number, or a
 * missing required key produces an empty read rather than a partially trusted
 * skill, and the caller denies the action. So does a value without the
 * {@link SkillItemSeal} this codec writes.</p>
 */
public final class SkillItemCodec {

    private final SkillItemKeys keys;
    private final SkillItemSeal seal;

    /**
     * @param keys The namespaced keys owned by this plugin.
     * @param seal Proves that this plugin wrote an item.
     */
    public SkillItemCodec(SkillItemKeys keys, SkillItemSeal seal) {
        this.keys = Objects.requireNonNull(keys, "keys");
        this.seal = Objects.requireNonNull(seal, "seal");
    }

    /**
     * Whether an item carries any of this plugin's persistent data keys.
     *
     * <p>Checked before {@link #read(ItemStack)} so an ordinary item is passed
     * over untouched, while an item that claims to be a skill but cannot be
     * parsed is still caught and denied.</p>
     *
     * @param item The item to inspect; may be null.
     * @return True when at least one of this plugin's keys is present.
     */
    public boolean isSkillItem(ItemStack item) {
        PersistentDataContainer container = containerOf(item);
        if (container == null) {
            return false;
        }
        return container.has(keys.skillCode(), PersistentDataType.STRING)
                || container.has(keys.profession(), PersistentDataType.STRING);
    }

    /**
     * Reads the skill data stored on an item.
     *
     * @param item The item to read; may be null.
     * @return An Optional containing the parsed data, or empty when the item is
     *         not a skill item, or its data is malformed or not sealed.
     */
    public Optional<SkillData> read(ItemStack item) {
        PersistentDataContainer container = containerOf(item);
        if (container == null) {
            return Optional.empty();
        }

        String skillCode = trimToNull(container.get(keys.skillCode(), PersistentDataType.STRING));
        String profession = ProfessionMatcher.normalize(
                container.get(keys.profession(), PersistentDataType.STRING));
        if (skillCode == null || profession == null) {
            return Optional.empty();
        }

        String displayName = container.get(keys.displayName(), PersistentDataType.STRING);
        String skillSkin = container.get(keys.skillSkin(), PersistentDataType.STRING);
        Integer cooldown = container.get(keys.cooldownSeconds(), PersistentDataType.INTEGER);

        try {
            SkillData skill = new SkillData(skillCode, profession, displayName, skillSkin,
                    cooldown == null ? 0 : cooldown);
            return seal.matches(skill, container.get(keys.seal(), PersistentDataType.STRING))
                    ? Optional.of(skill) : Optional.empty();
        } catch (IllegalArgumentException e) {
            // A crafted or truncated value: treat the item as malformed rather
            // than honouring part of it.
            return Optional.empty();
        }
    }

    /**
     * Writes skill data onto an item, replacing any data already stored.
     *
     * <p>Must run on the thread owning the item's holder. Inside an event
     * handler that is already true; deferred writes go through
     * {@code Schedulers.runForEntity}.</p>
     *
     * @param item  The item to stamp.
     * @param skill The data to store.
     * @return True when the data was written, false when the item has no
     *         {@link ItemMeta} to store it on (air, for example).
     */
    public boolean write(ItemStack item, SkillData skill) {
        Objects.requireNonNull(skill, "skill");
        if (item == null) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(keys.skillCode(), PersistentDataType.STRING, skill.skillCode());
        container.set(keys.profession(), PersistentDataType.STRING,
                ProfessionMatcher.normalize(skill.profession()));

        setOrRemove(container, keys.displayName(), skill.displayName());
        setOrRemove(container, keys.skillSkin(), skill.skillSkin());

        if (skill.hasCooldown()) {
            container.set(keys.cooldownSeconds(), PersistentDataType.INTEGER, skill.cooldownSeconds());
        } else {
            container.remove(keys.cooldownSeconds());
        }
        container.set(keys.seal(), PersistentDataType.STRING, seal.of(skill));

        item.setItemMeta(meta);
        return true;
    }

    /**
     * Removes every key this plugin owns from an item, turning it back into an
     * ordinary item.
     *
     * @param item The item to clear.
     * @return True when the item had meta to clear.
     */
    public boolean clear(ItemStack item) {
        if (item == null) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.remove(keys.skillCode());
        container.remove(keys.profession());
        container.remove(keys.displayName());
        container.remove(keys.skillSkin());
        container.remove(keys.cooldownSeconds());
        container.remove(keys.seal());

        item.setItemMeta(meta);
        return true;
    }

    /**
     * Gets the persistent data container of an item, if it has one.
     *
     * <p>Air carries no {@link ItemMeta}, so the meta check covers empty slots
     * too and no separate material test is needed.</p>
     *
     * @param item The item to inspect; may be null.
     * @return The container, or null when the item has no meta.
     */
    private PersistentDataContainer containerOf(ItemStack item) {
        if (item == null) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        return meta == null ? null : meta.getPersistentDataContainer();
    }

    /**
     * Trims a stored string and drops it when blank.
     * @param value The raw stored value.
     * @return The trimmed value, or null when absent or blank.
     */
    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * Stores an optional value, removing the key when the value is absent so a
     * cleared field never leaves a stale value behind.
     * @param container The container to write to.
     * @param key The key to set or remove.
     * @param value The value, or null to remove the key.
     */
    private static void setOrRemove(PersistentDataContainer container, org.bukkit.NamespacedKey key, String value) {
        if (value == null || value.isEmpty()) {
            container.remove(key);
        } else {
            container.set(key, PersistentDataType.STRING, value);
        }
    }
}
