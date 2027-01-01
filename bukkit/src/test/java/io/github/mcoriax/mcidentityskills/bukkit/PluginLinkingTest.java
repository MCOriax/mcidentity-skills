package io.github.mcoriax.mcidentityskills.bukkit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that the plugin class can be loaded next to an MCIdentity older than 9.0.0.
 *
 * <p>The enable-time check can only refuse an old core with a clear message if the
 * plugin class gets as far as {@code onEnable}. A class that names a core type in a
 * way the JVM has to resolve while verifying it fails earlier, with a bare class-loading
 * error. This test loads the plugin class in a loader that hides every core class and
 * asserts it links.</p>
 */
class PluginLinkingTest {

    private static final String CORE_PREFIX = "io.github.mcoriax.mcidentity.";
    private static final String ADDON_PREFIX = "io.github.mcoriax.mcidentityskills.";

    @Test
    @DisplayName("The plugin class links without the core classes it uses")
    void testLinksWithoutTheCore() {
        ClassLoader loader = new CoreHidingLoader(getClass().getClassLoader());

        assertTrue(MCIdentitySkillsLifecycle.coreSupported(getClass().getClassLoader()));
        assertFalse(MCIdentitySkillsLifecycle.coreSupported(loader), "the loader must really hide the core");

        Class<?> plugin = assertDoesNotThrow(() -> Class.forName(
                ADDON_PREFIX + "bukkit.MCIdentitySkillsPlugin", true, loader));
        assertDoesNotThrow(() -> Class.forName(ADDON_PREFIX + "bukkit.MCIdentitySkillsLifecycle", true, loader));
        assertSame(loader, plugin.getClassLoader());
    }

    /**
     * Defines this add-on's classes itself, so their references resolve through
     * it, and refuses every core class.
     */
    private static final class CoreHidingLoader extends ClassLoader {

        CoreHidingLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.startsWith(CORE_PREFIX)) {
                throw new ClassNotFoundException(name);
            }
            if (!name.startsWith(ADDON_PREFIX)) {
                return super.loadClass(name, resolve);
            }
            synchronized (getClassLoadingLock(name)) {
                Class<?> loaded = findLoadedClass(name);
                if (loaded == null) {
                    loaded = define(name);
                }
                if (resolve) {
                    resolveClass(loaded);
                }
                return loaded;
            }
        }

        private Class<?> define(String name) throws ClassNotFoundException {
            try (InputStream in = getParent().getResourceAsStream(name.replace('.', '/') + ".class")) {
                if (in == null) {
                    throw new ClassNotFoundException(name);
                }
                byte[] bytes = in.readAllBytes();
                return defineClass(name, bytes, 0, bytes.length);
            } catch (IOException e) {
                throw new ClassNotFoundException(name, e);
            }
        }
    }
}
