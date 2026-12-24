package io.github.mcoriax.mcidentityskills.bukkit;

import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import io.github.mcoriax.mcidentityskills.bukkit.pdc.SkillItemCodec;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Builds a skill item: a named player head carrying the skill data.
 */
public final class SkillItemFactory {

    private final SkillItemCodec codec;

    public SkillItemFactory(SkillItemCodec codec) {
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    /**
     * @param skill what the item defines
     * @return the item, or empty when the server cannot store the data on it
     */
    public Optional<ItemStack> create(SkillData skill) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return Optional.empty();
        }
        meta.setDisplayName(ChatColor.AQUA + "Skill: " + ChatColor.WHITE + skill.displayNameOrCode());
        meta.setLore(List.of(
                ChatColor.GRAY + "Profession: " + ChatColor.WHITE + skill.profession(),
                ChatColor.GRAY + "Right-click to cast."));
        item.setItemMeta(meta);
        return codec.write(item, skill) ? Optional.of(item) : Optional.empty();
    }
}
