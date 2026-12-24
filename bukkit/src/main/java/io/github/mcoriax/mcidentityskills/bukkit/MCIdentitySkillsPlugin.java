package io.github.mcoriax.mcidentityskills.bukkit;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * The class the server loads. It only hands the server's calls to {@link MCIdentitySkillsLifecycle};
 * the API of the plugin is {@code MCIdentitySkillsProvider}.
 */
public final class MCIdentitySkillsPlugin extends JavaPlugin {

    private MCIdentitySkillsLifecycle lifecycle;

    @Override
    public void onEnable() {
        lifecycle = new MCIdentitySkillsLifecycle(this);
        lifecycle.start();
    }

    @Override
    public void onDisable() {
        lifecycle.stop();
    }
}
