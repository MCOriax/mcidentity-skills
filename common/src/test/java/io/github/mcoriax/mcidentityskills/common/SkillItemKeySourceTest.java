package io.github.mcoriax.mcidentityskills.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SkillItemKeySourceTest {

    @TempDir
    private Path folder;

    @Test
    void aServerKeepsTheKeyItMade() throws IOException {
        String key = SkillItemKeySource.load("", folder.resolve("data/item.key"));

        assertEquals(key, SkillItemKeySource.load("", folder.resolve("data/item.key")));
        assertNotEquals(key, SkillItemKeySource.load("", folder.resolve("other.key")));
    }

    @Test
    void aConfiguredKeyIsUsedInsteadOfTheFile() throws IOException {
        String key = "k".repeat(32);

        assertEquals(key, SkillItemKeySource.load(" " + key + " ", folder.resolve("item.key")));
        assertFalse(Files.exists(folder.resolve("item.key")));
    }

    @Test
    void aShortOrEmptyKeyIsRefused() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> SkillItemKeySource.load("secret", folder.resolve("item.key")));
        Path empty = Files.createFile(folder.resolve("empty.key"));
        assertThrows(IllegalArgumentException.class, () -> SkillItemKeySource.load("", empty));
    }
}
