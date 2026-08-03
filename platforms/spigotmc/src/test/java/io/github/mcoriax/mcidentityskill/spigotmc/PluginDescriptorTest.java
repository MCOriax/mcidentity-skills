package io.github.mcoriax.mcidentityskill.spigotmc;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Asserts the player facing surface every shipped {@code plugin.yml} grants.
 *
 * <p>A player has exactly one command — a bare {@code /skill}, which opens the
 * menu they equip in — and every subcommand is administrative. That split lives
 * in a resource file no compiler checks, so it is asserted here: a node that
 * silently defaults to {@code true} would hand every player an administrative
 * command back, and nothing else in the build would notice.</p>
 *
 * <p>All four platform descriptors are read, not just this module's. They are
 * copies of one another, and a copy is exactly the kind of file that gets
 * edited three times out of four. Parsing them also catches a descriptor that
 * is not valid YAML at all, which a server would otherwise report at start up.</p>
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
            "mcoriax.mcidentity.skill.command.clear");

    /**
     * Locates the repository root by walking up to the file that defines the
     * build, so the test does not depend on which directory Gradle ran it from.
     *
     * @return The repository root.
     */
    private static File repositoryRoot() {
        File directory = new File("").getAbsoluteFile();
        while (directory != null && !new File(directory, "settings.gradle").isFile()) {
            directory = directory.getParentFile();
        }
        assertNotNull(directory, "could not locate the repository root");
        return directory;
    }

    /**
     * Every platform descriptor shipped by this repository.
     *
     * <p>Parsed with {@code load} rather than {@code loadConfiguration}: the
     * latter reports a bad file through {@code Bukkit.getLogger()}, which no
     * server has installed here, so an invalid descriptor would fail on the
     * logger instead of on the parse.</p>
     *
     * @return One parsed descriptor per platform module, paired with its path.
     * @throws Exception If a descriptor is missing or cannot be parsed.
     */
    private static List<Descriptor> descriptors() throws Exception {
        File platforms = new File(repositoryRoot(), "platforms");
        File[] modules = platforms.listFiles(File::isDirectory);
        assertNotNull(modules, "platforms/ must contain the platform modules");

        List<Descriptor> parsed = new ArrayList<>();
        for (File module : modules) {
            // Every platform module ships a descriptor, so a missing one is the
            // failure rather than a module to skip. Checked against the build
            // file so a module added later is covered without editing this test.
            if (!new File(module, "build.gradle").isFile()) {
                continue;
            }
            File file = new File(module, "src/main/resources/plugin.yml");
            assertTrue(file.isFile(), module.getName() + " must ship a plugin.yml");

            YamlConfiguration descriptor = new YamlConfiguration();
            try (InputStreamReader reader = new InputStreamReader(
                    new FileInputStream(file), StandardCharsets.UTF_8)) {
                descriptor.load(reader);
            }
            parsed.add(new Descriptor(module.getName(), descriptor));
        }

        assertFalse(parsed.isEmpty(), "no platform descriptor was found");
        return parsed;
    }

    /**
     * The declared default of a permission node.
     *
     * <p>A node is full of dots and the loader splits on them, so a node lands
     * in the tree as nested sections and a plain path lookup walks straight
     * back down it.</p>
     *
     * @param descriptor The parsed descriptor.
     * @param node       The permission node.
     * @return The declared default, or null when the node is not declared.
     */
    private static Object defaultOf(YamlConfiguration descriptor, String node) {
        return descriptor.get("permissions." + node + ".default");
    }

    @Test
    @DisplayName("Only the menu node is granted to every player")
    void testMenuIsTheOnlyPlayerNode() throws Exception {
        for (Descriptor descriptor : descriptors()) {
            assertEquals(true, defaultOf(descriptor.configuration(), PLAYER_NODE),
                    descriptor.module() + ": " + PLAYER_NODE
                            + " is the player's one command and must default to everyone");

            for (String node : ADMIN_NODES) {
                assertEquals("op", defaultOf(descriptor.configuration(), node),
                        descriptor.module() + ": " + node
                                + " is administrative and must default to operators");
            }
        }
    }

    @Test
    @DisplayName("The admin parent grants every subcommand at once")
    void testAdminParentGrantsEverySubcommand() throws Exception {
        for (Descriptor descriptor : descriptors()) {
            assertEquals("op", defaultOf(descriptor.configuration(), "mcoriax.mcidentity.skill.admin"),
                    descriptor.module() + ": the admin node must default to operators");

            for (String node : ADMIN_NODES) {
                assertEquals(true, descriptor.configuration()
                                .get("permissions.mcoriax.mcidentity.skill.admin.children." + node),
                        descriptor.module() + ": " + node + " must be a child of the admin node");
            }
        }
    }

    @Test
    @DisplayName("The command advertises the bare menu it opens")
    void testCommandUsageLeadsWithTheMenu() throws Exception {
        for (Descriptor descriptor : descriptors()) {
            String usage = descriptor.configuration().getString("commands.skill.usage");
            assertNotNull(usage, descriptor.module() + " must declare the skill command usage");
            assertTrue(usage.startsWith("/skill"),
                    descriptor.module() + ": usage must lead with the bare command, was: " + usage);
        }
    }

    /**
     * A parsed descriptor and the module it came from.
     *
     * @param module        The platform module directory name.
     * @param configuration The parsed descriptor.
     */
    private record Descriptor(String module, YamlConfiguration configuration) {
    }
}
