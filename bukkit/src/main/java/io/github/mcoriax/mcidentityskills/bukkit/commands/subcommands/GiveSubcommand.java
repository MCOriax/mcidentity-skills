package io.github.mcoriax.mcidentityskills.bukkit.commands.subcommands;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcoriax.mcidentityskills.bukkit.mythic.MythicSkillCaster;
import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages.CHAT;

/**
 * {@code /skill give <player> <skill> <profession> [cooldown]}: creates a
 * skill item and gives it to an online player.
 */
public final class GiveSubcommand implements SkillSubcommand {

    /**
     * The runtime facade writing the item.
     */
    private final MCIdentitySkillsProvider provider;

    /**
     * Used to validate skill IDs at creation time.
     */
    private final MythicSkillCaster caster;

    public GiveSubcommand(MCIdentitySkillsProvider provider, MythicSkillCaster caster) {
        this.provider = provider;
        this.caster = caster;
    }

    @Override
    public String permission() {
        return Permissions.GIVE;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 4) {
            CHAT.error(sender, "Usage: /skill give <player> <skill> <profession> [cooldown]");
            return;
        }

        Player target = sender.getServer().getPlayerExact(args[1]);
        if (target == null) {
            CHAT.error(sender, "Player '" + args[1] + "' is not online.");
            return;
        }

        int cooldown = 0;
        if (args.length >= 5) {
            try {
                cooldown = Integer.parseInt(args[4]);
            } catch (NumberFormatException e) {
                CHAT.error(sender, "Cooldown must be a whole number of seconds: " + args[4]);
                return;
            }
        }

        SkillData skill;
        try {
            skill = new SkillData(args[2], args[3], null, null, cooldown);
        } catch (IllegalArgumentException e) {
            CHAT.error(sender, "Could not create the skill item: " + e.getMessage());
            return;
        }
        provider.giveSkillItem(target.getUniqueId(), skill).thenAccept(given -> report(sender, target, skill, given));
    }

    private void report(CommandSender sender, Player target, SkillData skill, boolean given) {
        if (!given) {
            CHAT.error(sender, "Failed to create the skill item.");
            return;
        }
        // The item is still created: the skill may come from a pack or plugin that loads later.
        if (!provider.hasSkill(skill.skillCode()) && !caster.isKnownSkill(skill.skillCode())) {
            CHAT.info(sender, "Note: MythicMobs does not currently know the skill '"
                    + Messages.plain(skill.skillCode()) + "'.");
        }
        if (!sender.equals(target)) {
            CHAT.success(sender, "Gave a " + Messages.plain(skill.profession())
                    + " skill item to " + target.getName() + ".");
        }
    }
}
