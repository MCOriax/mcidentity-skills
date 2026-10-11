package io.github.mcoriax.mcidentityskill.bukkit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for how this add-on shares the scheduler types with the core plugin.
 *
 * <p>{@code PlatformScheduler}, {@code PlatformTask} and
 * {@code BukkitPlatformScheduler} come from the core at runtime. The {@code
 * Schedulers} registry does not: it is bound to this plugin's own instance, so
 * the core's static copy must never be used here.</p>
 */
class SharedSchedulerTest {

    private static final String CORE_PREFIX = "io.github.mcoriax.mcidentity.";

    private static final Pattern CORE_REGISTRY_IMPORT = Pattern.compile(
            "import\\s+(static\\s+)?io\\.github\\.mcoriax\\.mcidentity\\.bukkit\\.scheduler\\.(Schedulers|\\*)");

    @Test
    @DisplayName("The shared scheduler is found when the core provides it")
    void testFoundWhenCoreProvidesIt() {
        assertTrue(AbstractMCIdentitySkillPlugin.coreSchedulerAvailable(getClass().getClassLoader()));
    }

    @Test
    @DisplayName("A core without the shared scheduler is reported instead of failing later")
    void testReportedWhenCoreLacksIt() {
        ClassLoader withoutCore = new ClassLoader(getClass().getClassLoader()) {
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if (name.startsWith(CORE_PREFIX)) {
                    throw new ClassNotFoundException(name);
                }
                return super.loadClass(name, resolve);
            }
        };

        assertFalse(AbstractMCIdentitySkillPlugin.coreSchedulerAvailable(withoutCore));
    }

    @Test
    @DisplayName("No add-on source imports the core's static Schedulers registry")
    void testNeverSharesTheCoreRegistry() throws IOException {
        Path root = Path.of("").toAbsolutePath().getParent();
        List<Path> offenders;
        try (Stream<Path> files = Stream.of(root.resolve("bukkit"), root.resolve("platforms"))
                .flatMap(SharedSchedulerTest::walk)) {
            offenders = files
                    .filter(f -> f.toString().endsWith(".java"))
                    .filter(f -> f.toString().contains("src" + java.io.File.separator + "main"))
                    .filter(f -> importsCoreRegistry(f))
                    .toList();
        }

        assertTrue(offenders.isEmpty(),
                "these files import the core's Schedulers, whose static scheduler is bound to the core plugin: "
                        + offenders);
    }

    private static Stream<Path> walk(Path dir) {
        try {
            return Files.walk(dir);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static boolean importsCoreRegistry(Path file) {
        try {
            return CORE_REGISTRY_IMPORT.matcher(Files.readString(file)).find();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
