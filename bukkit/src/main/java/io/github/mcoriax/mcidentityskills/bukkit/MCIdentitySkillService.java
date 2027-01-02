package io.github.mcoriax.mcidentityskills.bukkit;

import io.github.mcengine.mclibs.common.log.LogDraft;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentityskills.api.model.SkillAccess;
import io.github.mcoriax.mcidentityskills.api.model.SkillAccessResult;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import io.github.mcoriax.mcidentityskills.bukkit.event.MCIdentitySkillEquipEvent;
import io.github.mcoriax.mcidentityskills.bukkit.event.MCIdentitySkillEvent;
import io.github.mcoriax.mcidentityskills.bukkit.event.MCIdentitySkillUseEvent;
import io.github.mcoriax.mcidentityskills.bukkit.mythic.MythicSkillCaster;
import io.github.mcoriax.mcidentityskills.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages;
import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;
import io.github.mcoriax.mcidentityskills.common.SkillCooldowns;
import io.github.mcoriax.mcidentityskills.common.SkillHandlers;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.Objects;

import static io.github.mcoriax.mcidentityskills.bukkit.util.SkillMessages.CHAT;

/**
 * The runtime facade every listener and command goes through.
 *
 * <p>It holds the three collaborators that make a skill item work — the codec
 * that reads the item's persistent data container, the policy that decides
 * whether the holder's profession allows it, and the bridge that hands the skill
 * to MythicMobs — and sequences them so the order is written down once instead
 * of in every handler.</p>
 *
 * <p>That order matters: read the item, check the profession, fire the
 * cancellable event, and only then cast. Nothing is ever cast for a player whose
 * profession was not matched first.</p>
 */
public final class MCIdentitySkillService {

    private final Plugin plugin;
    private final SkillItemCodec codec;
    private final MCIdentitySkillsProvider provider;
    private final SkillHandlers handlers;
    private final MythicSkillCaster caster;
    private final PluginLog log;
    private final SkillCooldowns cooldowns;

    /**
     * @param plugin The owning plugin, used to fire events.
     * @param codec Reads and writes skill data on items.
     * @param provider Answers the profession check.
     * @param handlers The custom skills.
     * @param cooldowns The running cooldowns.
     * @param caster Hands allowed skills to MythicMobs.
     * @param log Where every use of a skill is written.
     */
    public MCIdentitySkillService(Plugin plugin, SkillItemCodec codec,
                                  MCIdentitySkillsProvider provider, SkillHandlers handlers,
                                  SkillCooldowns cooldowns, MythicSkillCaster caster, PluginLog log) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.provider = Objects.requireNonNull(provider, "provider");
        this.handlers = Objects.requireNonNull(handlers, "handlers");
        this.cooldowns = Objects.requireNonNull(cooldowns, "cooldowns");
        this.caster = Objects.requireNonNull(caster, "caster");
        this.log = Objects.requireNonNull(log, "log");
    }

    /**
     * One item read paired with the decision made about it.
     *
     * <p>The persistent data container is read once per action and the parsed
     * value carried alongside the outcome, so a single equip or use never
     * deserializes the same item's meta twice.</p>
     *
     * @param skill  The parsed skill data, or null when the item is not a skill
     *               item or its data is malformed.
     * @param result The access outcome for the player attempting the action.
     */
    public record Evaluation(SkillData skill, SkillAccessResult result) {

        /**
         * Whether the action may proceed.
         * @return True when the outcome allows it.
         */
        public boolean isAllowed() {
            return result.isAllowed();
        }

        /**
         * Whether this plugin has any claim on the item at all.
         * @return True when the item carries none of this plugin's keys.
         */
        public boolean isOrdinaryItem() {
            return result.access() == SkillAccess.NOT_A_SKILL_ITEM;
        }
    }

    /**
     * @return The codec used to read and write skill items.
     */
    public SkillItemCodec codec() {
        return codec;
    }

    /**
     * @return The in-memory re-use guard for items declaring a cooldown.
     */
    public SkillCooldowns cooldowns() {
        return cooldowns;
    }

    /**
     * Strips the skill data of a held item and writes that to the log.
     * @param player The holder.
     * @param item   The skill item.
     * @return False when the item cannot store skill data.
     */
    public boolean clear(Player player, ItemStack item) {
        String skill = codec.read(item).map(SkillData::skillCode).orElse(null);
        boolean cleared = codec.clear(item);
        if (cleared) {
            log.record(LogDraft.audit("skill.cleared").player(player.getUniqueId()).with("skill", skill));
        }
        return cleared;
    }

    /**
     * Whether an item carries this plugin's persistent data keys at all.
     * @param item The item to inspect; may be null.
     * @return True when the item claims to be a skill item.
     */
    public boolean isSkillItem(ItemStack item) {
        return codec.isSkillItem(item);
    }

    /**
     * Reads an item and checks whether a player may equip or use it.
     *
     * <p>An item carrying none of this plugin's keys is reported as an ordinary
     * item so callers leave it alone; an item carrying keys that will not parse
     * is reported as malformed and denied.</p>
     *
     * @param player The player attempting the action.
     * @param item   The item involved; may be null.
     * @return The parsed data and the outcome, including the professions needed
     *         to explain a denial.
     */
    public Evaluation check(Player player, ItemStack item) {
        if (!codec.isSkillItem(item)) {
            return new Evaluation(null, SkillAccessResult.notASkillItem());
        }
        // Empty means the item claims to be a skill but will not parse. The
        // policy denies that rather than honouring part of it.
        SkillData skill = codec.read(item).orElse(null);
        SkillAccessResult result = provider.checkSkill(player == null ? null : player.getUniqueId(), skill);
        return new Evaluation(skill, result);
    }

    /**
     * Runs the full equip flow for a skill item.
     *
     * @param player The player equipping the item.
     * @param item   The item being equipped.
     * @return True when the equip may proceed. False means the caller should
     *         block it; the player has already been told why.
     */
    public boolean tryEquip(Player player, ItemStack item) {
        Evaluation evaluation = check(player, item);

        // An ordinary item is not ours to block, and the player is told nothing.
        if (evaluation.isOrdinaryItem()) {
            return true;
        }

        if (!evaluation.isAllowed()) {
            SkillMessages.denied(player, evaluation.result());
            return false;
        }

        MCIdentitySkillEquipEvent event =
                new MCIdentitySkillEquipEvent(player, item, evaluation.skill());
        return passes(player, event);
    }

    /**
     * Runs the full use flow for a skill item, casting it through MythicMobs
     * when everything allows it.
     *
     * @param player The player using the item.
     * @param item   The item being used.
     * @return True when the skill was cast.
     */
    public boolean tryUse(Player player, ItemStack item) {
        Evaluation evaluation = check(player, item);

        if (evaluation.isOrdinaryItem()) {
            return false;
        }

        if (!evaluation.isAllowed()) {
            SkillMessages.denied(player, evaluation.result());
            if (evaluation.skill() != null) {
                used(player, evaluation.skill(), "refused");
            }
            return false;
        }

        SkillData skill = evaluation.skill();

        long remaining = cooldowns.remainingMillis(player.getUniqueId(), skill.skillCode());
        if (remaining > 0L) {
            CHAT.error(player, "That skill is on cooldown for another "
                    + SkillCooldowns.format(remaining) + ".");
            return false;
        }

        MCIdentitySkillUseEvent event = new MCIdentitySkillUseEvent(player, item, skill);
        if (!passes(player, event)) {
            used(player, skill, "cancelled");
            return false;
        }

        boolean cast = handlers.has(skill.skillCode())
                ? handlers.cast(player.getUniqueId(), skill)
                : caster.cast(player, skill);
        used(player, skill, cast ? "done" : "failed");
        if (!cast) {
            CHAT.error(player, "That skill could not be cast right now.");
            return false;
        }

        cooldowns.start(player.getUniqueId(), skill.skillCode(), skill.cooldownSeconds());
        return true;
    }

    private void used(Player player, SkillData skill, String result) {
        log.record(LogDraft.activity("skill.used").player(player.getUniqueId()).with("skill", skill.skillCode())
                .with("result", result));
    }

    /**
     * Fires a cancellable skill event and reports a cancellation to the player.
     *
     * @param player       The player acting.
     * @param event        The event to fire.
     * @param cancelReason Reads the reason a listener gave, if any.
     * @param <E>          The event type.
     * @return True when no listener cancelled the action.
     */
    private boolean passes(Player player, MCIdentitySkillEvent event) {
        plugin.getServer().getPluginManager().callEvent(event);
        if (!event.isCancelled()) {
            return true;
        }
        if (event.getCancelReason() != null) {
            CHAT.error(player, event.getCancelReason());
        }
        return false;
    }
}
