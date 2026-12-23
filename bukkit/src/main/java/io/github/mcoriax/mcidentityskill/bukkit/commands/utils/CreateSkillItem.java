package io.github.mcoriax.mcidentityskill.bukkit.commands.utils;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcoriax.mcidentityskill.api.model.SkillData;
import io.github.mcoriax.mcidentityskill.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskill.bukkit.mythic.MythicSkillCaster;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

import static io.github.mcoriax.mcidentityskill.bukkit.util.SkillMessages.CHAT;

/**
 * Builds a skill item for {@code /skill give}.
 *
 * <p>The produced item is an ordinary {@link ItemStack} carrying its skill code
 * and profession in its persistent data container. Nothing is recorded anywhere
 * else — once the item leaves this method the plugin has no memory of having
 * created it, and the item alone determines what it does and who may use it.</p>
 */
public final class CreateSkillItem {

    /**
     * The material used for a skill item.
     *
     * <p>A player head reads as equipment rather than a resource, and carries
     * the model data a skill skin renders. It is placeable in vanilla, so
     * {@code SkillPlaceListener} refuses to let one be set down as a block.</p>
     */
    private static final Material SKILL_MATERIAL = Material.PLAYER_HEAD;

    private CreateSkillItem() {
    }

    /**
     * Creates the skill item and gives it to the player.
     *
     * @param service    The runtime facade owning the codec.
     * @param caster     Used to warn when MythicMobs does not know the skill.
     * @param target     The player receiving the item.
     * @param skillCode  The MythicMobs skill ID.
     * @param profession The profession allowed to hold and cast the item.
     * @param cooldown   The local re-use guard in seconds; 0 to leave cooldown
     *                   entirely to MythicMobs.
     * @return True when the item was created and given.
     */
    public static boolean execute(MCIdentitySkillService service, MythicSkillCaster caster,
                                  Player target, String skillCode, String profession, int cooldown) {
        SkillData skill;
        try {
            skill = new SkillData(skillCode, profession, null, null, cooldown);
        } catch (IllegalArgumentException e) {
            CHAT.error(target, "Could not create the skill item: " + e.getMessage());
            return false;
        }

        ItemStack item = new ItemStack(SKILL_MATERIAL);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            CHAT.error(target, "Failed to create the skill item.");
            return false;
        }

        meta.setDisplayName(ChatColor.AQUA + "Skill: " + ChatColor.WHITE + skill.displayNameOrCode());
        meta.setLore(List.of(
                ChatColor.GRAY + "Profession: " + ChatColor.WHITE + skill.profession(),
                ChatColor.GRAY + "Right-click to cast."));
        item.setItemMeta(meta);

        if (!service.codec().write(item, skill)) {
            CHAT.error(target, "Failed to write the skill data onto the item.");
            return false;
        }

        target.getInventory().addItem(item);

        // A skill ID MythicMobs cannot resolve is worth knowing about now rather
        // than the first time somebody right-clicks. The item is still created:
        // the skill may be defined in a MythicMobs pack that loads later.
        if (!caster.isKnownSkill(skill.skillCode())) {
            CHAT.info(target, "Note: MythicMobs does not currently know the skill '"
                    + Messages.plain(skill.skillCode()) + "'.");
        }
        return true;
    }
}
