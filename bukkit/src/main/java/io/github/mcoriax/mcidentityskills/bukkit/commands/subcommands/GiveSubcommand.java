package io.github.mcoriax.mcidentityskills.bukkit.commands.subcommands;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskills.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskills.bukkit.commands.utils.CreateSkillItem;
import io.github.mcoriax.mcidentityskills.bukkit.mythic.MythicSkillCaster;
import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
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
    private final MCIdentitySkillService service;

    /**
     * Used to validate skill IDs at creation time.
     */
    private final MythicSkillCaster caster;
    private final PlatformScheduler scheduler;

    /**
     * @param service   The runtime facade.
     * @param caster    Used to validate skill IDs at creation time.
     * @param scheduler Reaches the thread that owns the target.
     */
    public GiveSubcommand(MCIdentitySkillService service, MythicSkillCaster caster,
                          PlatformScheduler scheduler) {
        this.service = service;
        this.caster = caster;
        this.scheduler = scheduler;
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

        if (CreateSkillItem.execute(service, caster, scheduler, sender, target, args[2], args[3], cooldown)
                && !sender.equals(target)) {
            CHAT.success(sender, "Gave a " + Messages.plain(args[3])
                    + " skill item to " + target.getName() + ".");
        }
    }
}
