package io.github.mcoriax.mcidentityskills.common;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ProviderIsAnApiFileTest {

    private static final Pattern LOGIC = Pattern.compile(
            "for \\(|while \\(|\\.stream\\(\\)|synchronized|new Thread|static [^;(]*\\binstance\\b");

    @Test
    void theProviderHoldsNoLogic() throws IOException {
        String source = Files.readString(Path.of(
                "src/main/java/io/github/mcoriax/mcidentityskills/common/MCIdentitySkillsProvider.java"));
        assertFalse(LOGIC.matcher(source).find(), "Move the logic into a class next to the provider");
    }
}
