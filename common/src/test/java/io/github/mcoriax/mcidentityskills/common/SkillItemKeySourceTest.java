package io.github.mcoriax.mcidentityskills.common;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillItemKeySourceTest {

    private final List<String> saved = new ArrayList<>();

    @Test
    void aMissingKeyIsMadeAndSaved() {
        String key = SkillItemKeySource.load("", this.saved::add);

        assertEquals(List.of(key), this.saved);
        assertEquals(key, SkillItemKeySource.load(key, this.saved::add));
        assertNotEquals(key, SkillItemKeySource.load("", this.saved::add));
    }

    @Test
    void aConfiguredKeyIsUsedAndNotSavedAgain() {
        String key = "k".repeat(32);

        assertEquals(key, SkillItemKeySource.load(" " + key + " ", this.saved::add));
        assertTrue(this.saved.isEmpty());
    }

    @Test
    void aShortKeyIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> SkillItemKeySource.load("secret", this.saved::add));
    }
}
