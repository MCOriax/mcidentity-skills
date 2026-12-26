package io.github.mcoriax.mcidentityskills.common;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.function.Consumer;

/**
 * Finds the secret key skill items are sealed with: the configured one, or a
 * random one that is made once and saved.
 */
public final class SkillItemKeySource {

    /** Players see the seal of an item, so a short key could be guessed. */
    private static final int MIN_LENGTH = 32;
    private static final int RANDOM_BYTES = 32;

    private SkillItemKeySource() {
    }

    /**
     * @param configured The key from the settings; blank to make one.
     * @param save       Keeps a key that was made, for the next start.
     * @return The key.
     * @throws IllegalArgumentException If the key is too short.
     */
    public static String load(String configured, Consumer<String> save) {
        if (configured.isBlank()) {
            String key = random();
            save.accept(key);
            return key;
        }
        String key = configured.trim();
        if (key.length() < MIN_LENGTH) {
            throw new IllegalArgumentException("The skill item key needs at least " + MIN_LENGTH + " characters");
        }
        return key;
    }

    private static String random() {
        byte[] random = new byte[RANDOM_BYTES];
        new SecureRandom().nextBytes(random);
        return Base64.getEncoder().encodeToString(random);
    }
}
