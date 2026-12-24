package io.github.mcoriax.mcidentityskills.bukkit;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Asserts the player facing surface the shipped {@code plugin.yml} grants.
 *
 * <p>A player has exactly one command, a bare {@code /skill}, which opens the
 * menu they equip in; every subcommand is administrative. That split lives in a
 * resource file no compiler checks: a node that silently defaults to {@code true}
 * would hand every player an administrative command.</p>
 */
class PluginDescriptorTest {

    /**
     * The only node a player holds by default.
     */
    private static final String PLAYER_NODE = "mcoriax.mcidentity.skill.command.gui";

    /**
     * The nodes that must reach operators only.
     */
    private static final List<String> ADMIN_NODES = List.of(
            "mcoriax.mcidentity.skill.command.info",
            "mcoriax.mcidentity.skill.command.equip",
            "mcoriax.mcidentity.skill.command.give",
            "mcoriax.mcidentity.skill.command.clear",
            "mcoriax.mcidentity.skill.command.version");

    private static YamlConfiguration resource(String name) throws Exception {
        // load, not loadConfiguration: the latter reports a bad file through
        // Bukkit.getLogger(), which no server has installed here.
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.load(new File("../platforms/engine/src/main/resources", name));
        return yaml;
    }

    private static Object defaultOf(YamlConfiguration descriptor, String node) {
        return descriptor.get("permissions." + node + ".default");
    }

    @Test
    @DisplayName("Only the menu node is granted to every player")
    void testMenuIsTheOnlyPlayerNode() throws Exception {
        YamlConfiguration descriptor = resource("plugin.yml");

        assertEquals(true, defaultOf(descriptor, PLAYER_NODE));
        for (String node : ADMIN_NODES) {
            assertEquals("op", defaultOf(descriptor, node), node + " must default to operators");
        }
    }

    @Test
    @DisplayName("The admin parent grants every subcommand at once")
    void testAdminParentGrantsEverySubcommand() throws Exception {
        YamlConfiguration descriptor = resource("plugin.yml");

        assertEquals("op", defaultOf(descriptor, "mcoriax.mcidentity.skill.admin"));
        for (String node : ADMIN_NODES) {
            assertEquals(true, descriptor.get("permissions.mcoriax.mcidentity.skill.admin.children." + node),
                    node + " must be a child of the admin node");
        }
    }

    @Test
    @DisplayName("The command advertises the bare menu it opens")
    void testCommandUsageLeadsWithTheMenu() throws Exception {
        String usage = resource("plugin.yml").getString("commands.skill.usage");

        assertNotNull(usage, "the skill command must declare its usage");
        assertTrue(usage.startsWith("/skill"), "usage must lead with the bare command, was: " + usage);
    }

    @Test
    @DisplayName("The descriptor names the plugin class and the plugins it needs")
    void testMainAndDependencies() throws Exception {
        YamlConfiguration descriptor = resource("plugin.yml");

        assertEquals(MCIdentitySkillsPlugin.class.getName(), descriptor.getString("main"));
        assertEquals(List.of("MCLibs", "MCIdentity"), descriptor.getStringList("depend"));
    }

    @Test
    @DisplayName("The plugin ships disabled")
    void testShipsDisabled() throws Exception {
        assertEquals(false, resource("config.yml").get("enable"));
    }
}
