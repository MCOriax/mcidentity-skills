package io.github.mcoriax.mcidentityskills.bukkit.commands.subcommands;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskills.bukkit.MCIdentitySkillService;
import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;
import io.github.mcoriax.mcidentityskills.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityskills.bukkit.util.EquipResultMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import static io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages.CHAT;

/**
 * {@code /skill equip <slot>}: equips the held skill item into a slot.
 *
 * <p>Administrative, and kept only for the cases a click cannot cover:
 * scripting a slot from the console-facing tooling, or filling a slot for a
 * player who is troubleshooting one. Players equip in the menu instead.</p>
 *
 * <p>Deliberately offers no inverse: an equipped skill is permanent, so an
 * occupied slot is refused rather than replaced.</p>
 */
public final class EquipSubcommand implements SkillSubcommand {

    /**
     * The duplicate-skill refusal worded for the command.
     */
    private static final String DUPLICATE_MESSAGE =
            "That skill is already equipped in another slot. A skill can only be held in one slot.";

    /**
     * The runtime facade owning the item codec.
     */
    private final MCIdentitySkillService service;

    private final MCIdentitySkillsProvider provider;

    private final PlatformScheduler scheduler;

    /**
     * @param service      The runtime facade.
     * @param provider     The equip rules.
     * @param scheduler    Reaches the thread that owns a player.
     */
    public EquipSubcommand(MCIdentitySkillService service, MCIdentitySkillsProvider provider,
                           PlatformScheduler scheduler) {
        this.service = service;
        this.provider = provider;
        this.scheduler = scheduler;
    }

    @Override
    public String permission() {
        return Permissions.EQUIP;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            CHAT.error(sender, "Only a player can equip a skill.");
            return;
        }
        if (args.length < 2) {
            CHAT.error(player, "Usage: /skill equip <slot>");
            return;
        }
        int slot;
        try {
            slot = Integer.parseInt(args[1].trim());
        } catch (NumberFormatException e) {
            CHAT.error(player, "Slot must be a number.");
            return;
        }

        ItemStack held = player.getInventory().getItemInMainHand();
        if (!service.codec().isSkillItem(held)) {
            CHAT.error(player, "Hold the skill item you want to equip.");
            return;
        }

        provider.equipHeldSkill(player.getUniqueId(), slot).thenAccept(result ->
                scheduler.runForEntity(player, () ->
                        EquipResultMessages.send(player, slot, result, DUPLICATE_MESSAGE)));
    }
}
