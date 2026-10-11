package io.github.mcoriax.mcidentityskill.engine;

import io.github.mcoriax.mcidentity.bukkit.scheduler.BukkitPlatformScheduler;
import io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskill.engine.MCIdentitySkillEnginePlugin.ServerPlatform;
import io.github.mcoriax.mcidentityskill.foliamc.scheduler.FoliaPlatformScheduler;
import org.bukkit.plugin.Plugin;

/**
 * Builds the scheduler that matches the detected server platform.
 * <p>
 * Kept out of {@link MCIdentitySkillEnginePlugin} on purpose. The scheduler
 * types come from the core plugin, and a class that returns a concrete
 * scheduler as a {@link PlatformScheduler} needs the core's interface the moment
 * it is verified. Living here, that lookup waits until the factory is first
 * called, which is after the enable-time check has had the chance to refuse an
 * old core with a clear message instead of a class-loading error.
 * </p>
 */
final class EngineSchedulers {

    private EngineSchedulers() {
    }

    /**
     * Creates the scheduler for a platform.
     * @param plugin   The plugin the scheduler schedules tasks for.
     * @param platform The platform the server is running.
     * @return the region-aware scheduler on Folia, the classic Bukkit scheduler elsewhere.
     */
    static PlatformScheduler create(Plugin plugin, ServerPlatform platform) {
        if (platform == ServerPlatform.FOLIA) {
            return new FoliaPlatformScheduler(plugin);
        }
        return new BukkitPlatformScheduler(plugin);
    }
}
