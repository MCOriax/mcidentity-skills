package io.github.mcoriax.mcidentityskills.bukkit;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcengine.mclibs.bukkit.message.PlayerAlerts;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.common.log.LogContext;
import io.github.mcengine.mclibs.common.log.LogDraft;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
import io.github.mcoriax.mcidentityskills.api.model.SkillData;
import io.github.mcoriax.mcidentityskills.bukkit.pdc.SkillItemCodec;
import io.github.mcoriax.mcidentityskills.bukkit.util.StoredSkillItem;
import io.github.mcoriax.mcidentityskills.bukkit.util.PlayerItems;
import io.github.mcoriax.mcidentityskills.common.SkillServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The provider's server work, each on the thread that owns the player.
 */
public final class BukkitSkillServer implements SkillServer {

    private static final Logger LOGGER = Logger.getLogger(BukkitSkillServer.class.getName());

    private final PlatformScheduler scheduler;
    private final SkillItemCodec codec;
    private final SkillItemFactory factory;
    private final SkillEquipService equips;
    private final PluginLog log;
    private final PlayerAlerts alerts;

    public BukkitSkillServer(PlatformScheduler scheduler, SkillItemCodec codec, SkillEquipService equips,
                             PluginLog log, PlayerAlerts alerts) {
        this.alerts = Objects.requireNonNull(alerts, "alerts");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.factory = new SkillItemFactory(codec);
        this.equips = Objects.requireNonNull(equips, "equips");
        this.log = Objects.requireNonNull(log, "log");
    }

    @Override
    public CompletableFuture<EquipResult> equipHeld(UUID playerUuid, int slot) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) {
            return CompletableFuture.completedFuture(EquipResult.PLAYER_OFFLINE);
        }
        return onPlayer(player,
                () -> equips.equip(player, slot, player.getInventory().getItemInMainHand()),
                () -> CompletableFuture.completedFuture(EquipResult.PLAYER_OFFLINE))
                .thenCompose(result -> result);
    }

    @Override
    public CompletableFuture<Map<Integer, Optional<SkillData>>> decode(UUID playerUuid, Map<Integer, String> items) {
        Supplier<Map<Integer, Optional<SkillData>>> work = () -> {
            Map<Integer, Optional<SkillData>> skills = new TreeMap<>();
            items.forEach((slot, payload) -> skills.put(slot, read(slot, payload)));
            return skills;
        };
        if (items.isEmpty()) {
            return CompletableFuture.completedFuture(Map.of());
        }
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) {
            CompletableFuture<Map<Integer, Optional<SkillData>>> answer = new CompletableFuture<>();
            scheduler.runGlobal(() -> complete(answer, work));
            return answer;
        }
        return onPlayer(player, work, () -> {
            throw new IllegalStateException("The player left while the skills were read");
        });
    }

    @Override
    public CompletableFuture<Boolean> give(UUID playerUuid, SkillData skill) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) {
            return CompletableFuture.completedFuture(false);
        }
        // The item is given in the thread of the player, and still belongs to who asked for it.
        LogContext now = LogContext.current();
        return onPlayer(player, () -> {
            Optional<ItemStack> item = factory.create(skill);
            item.ifPresent(created -> PlayerItems.give(player, created));
            now.run(() -> log.record(LogDraft.audit("skill.given").player(playerUuid).with("skill", skill.skillCode())
                    .with("result", item.isPresent() ? "done" : "failed")));
            if (item.isPresent()) {
                alerts.good(playerUuid, "skill_received", "You got a skill item for the profession "
                        + Messages.plain(skill.profession()) + ": " + Messages.plain(skill.skillCode()) + ".");
            }
            return item.isPresent();
        }, () -> false);
    }

    private Optional<SkillData> read(int slot, String payload) {
        try {
            return codec.read(StoredSkillItem.decode(payload));
        } catch (RuntimeException e) {
            LOGGER.log(Level.FINE, "Equipped skill in slot " + slot + " could not be decoded", e);
            return Optional.empty();
        }
    }

    private <T> CompletableFuture<T> onPlayer(Player player, Supplier<T> work, Supplier<T> gone) {
        CompletableFuture<T> answer = new CompletableFuture<>();
        if (scheduler.owns(player)) {
            complete(answer, work);
        } else {
            scheduler.runForEntity(player, () -> complete(answer, work), () -> complete(answer, gone));
        }
        return answer;
    }

    private static <T> void complete(CompletableFuture<T> answer, Supplier<T> work) {
        try {
            answer.complete(work.get());
        } catch (RuntimeException e) {
            answer.completeExceptionally(e);
        }
    }
}
