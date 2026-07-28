package io.github.mcoriax.mcidentityskill.foliamc;

import io.github.mcoriax.mcidentityskill.bukkit.AbstractMCIdentitySkillPlugin;
import io.github.mcoriax.mcidentityskill.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityskill.foliamc.scheduler.FoliaPlatformScheduler;

/**
 * Folia entry point.
 * <p>
 * Installs the region-aware Folia scheduler so item and inventory writes land on
 * the thread owning the player's region; the rest of the bootstrap is inherited
 * from {@link AbstractMCIdentitySkillPlugin}.
 * </p>
 */
public class MCIdentitySkillPlugin extends AbstractMCIdentitySkillPlugin {

    @Override
    protected PlatformScheduler createScheduler() {
        return new FoliaPlatformScheduler(this);
    }
}
