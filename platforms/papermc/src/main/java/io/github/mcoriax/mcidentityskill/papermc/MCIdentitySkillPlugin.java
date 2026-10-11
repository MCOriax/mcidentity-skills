package io.github.mcoriax.mcidentityskill.papermc;

import io.github.mcoriax.mcidentity.bukkit.scheduler.BukkitPlatformScheduler;
import io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskill.bukkit.AbstractMCIdentitySkillPlugin;

/**
 * PaperMC entry point.
 * <p>
 * Paper still ticks the whole world on a single main thread, so it shares the
 * classic Bukkit scheduler with SpigotMC; the rest of the bootstrap is inherited
 * from {@link AbstractMCIdentitySkillPlugin}.
 * </p>
 */
public class MCIdentitySkillPlugin extends AbstractMCIdentitySkillPlugin {

    @Override
    protected PlatformScheduler createScheduler() {
        return new BukkitPlatformScheduler(this);
    }
}
