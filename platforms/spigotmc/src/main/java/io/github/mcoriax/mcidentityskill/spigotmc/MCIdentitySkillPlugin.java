package io.github.mcoriax.mcidentityskill.spigotmc;

import io.github.mcoriax.mcidentityskill.bukkit.AbstractMCIdentitySkillPlugin;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.BukkitPlatformScheduler;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.PlatformScheduler;

/**
 * SpigotMC entry point.
 * <p>
 * Installs the classic Bukkit scheduler; the rest of the bootstrap is inherited
 * from {@link AbstractMCIdentitySkillPlugin}.
 * </p>
 */
public class MCIdentitySkillPlugin extends AbstractMCIdentitySkillPlugin {

    @Override
    protected PlatformScheduler createScheduler() {
        return new BukkitPlatformScheduler(this);
    }
}
