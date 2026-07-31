package io.github.mcoriax.mcidentityskill.common;

import io.github.mcoriax.mcidentityskill.api.db.IMCIdentitySkillDB;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The facade every caller goes through for equipped skills, and the singleton
 * integrating plugins resolve.
 *
 * <p>Mirrors {@code MCIdentityRuneProvider} in MCIdentityRune: it delegates to
 * whichever backend the server configured, so nothing above it ever sees SQL,
 * Mongo, or HTTP.</p>
 *
 * <p>Every method takes an <strong>identity</strong> UUID. There is deliberately
 * no player-keyed overload: equipped skills belong to identities, and offering
 * a convenience method keyed by player would make the most damaging mistake in
 * this plugin the easiest one to write.</p>
 */
public class MCIdentitySkillStorageProvider {

    /**
     * The singleton instance, published for integrating plugins.
     */
    public static MCIdentitySkillStorageProvider instance;

    /**
     * The configured storage backend.
     */
    private final IMCIdentitySkillDB database;

    /**
     * Creates the provider and publishes it as the singleton.
     *
     * @param database The configured storage backend.
     */
    public MCIdentitySkillStorageProvider(IMCIdentitySkillDB database) {
        this.database = Objects.requireNonNull(database, "database");
        instance = this;
    }

    /**
     * Whether a provider with a backend has been created.
     *
     * @return True once the plugin has wired its storage.
     */
    public static boolean hasDatabase() {
        return instance != null && instance.database != null;
    }

    /**
     * @return The configured storage backend.
     */
    public IMCIdentitySkillDB getDatabase() {
        return database;
    }

    /**
     * Reads the skills an identity has equipped.
     *
     * @param identityUuid The UUID of the identity.
     * @return A future containing slot number to Base64 skill item.
     */
    public CompletableFuture<Map<Integer, String>> getEquippedSkills(UUID identityUuid) {
        return database.getEquippedSkills(identityUuid);
    }

    /**
     * Equips a skill item into a slot, or clears the slot.
     *
     * @param identityUuid The UUID of the identity.
     * @param slot         The slot number.
     * @param skillItem    The Base64 serialised skill item, or null to clear.
     * @return A future that completes when saved.
     */
    public CompletableFuture<Void> setEquippedSkill(UUID identityUuid, int slot, String skillItem) {
        return database.setEquippedSkill(identityUuid, slot, skillItem);
    }
}
