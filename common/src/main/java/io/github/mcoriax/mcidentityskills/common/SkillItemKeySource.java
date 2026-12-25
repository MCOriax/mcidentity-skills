package io.github.mcoriax.mcidentityskills.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Finds the secret key skill items are sealed with: the configured one, or a
 * random one this server makes once and keeps in a file.
 */
public final class SkillItemKeySource {

    /** Players see the seal of an item, so a short key could be guessed. */
    private static final int MIN_LENGTH = 32;
    private static final int RANDOM_BYTES = 32;

    private SkillItemKeySource() {
    }

    /**
     * @param configured The key from the settings; blank to use the file.
     * @param file       The file with the key of this server, made when it is missing.
     * @return The key.
     * @throws IOException              If the file cannot be read or written.
     * @throws IllegalArgumentException If the key is too short.
     */
    public static String load(String configured, Path file) throws IOException {
        String key = configured.isBlank() ? fromFile(file) : configured.trim();
        if (key.length() < MIN_LENGTH) {
            throw new IllegalArgumentException("The skill item key needs at least " + MIN_LENGTH + " characters");
        }
        return key;
    }

    private static String fromFile(Path file) throws IOException {
        if (Files.exists(file)) {
            return Files.readString(file).trim();
        }
        byte[] random = new byte[RANDOM_BYTES];
        new SecureRandom().nextBytes(random);
        String key = Base64.getEncoder().encodeToString(random);
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.writeString(file, key, StandardOpenOption.CREATE_NEW);
        return key;
    }
}
