package io.github.mcoriax.mcidentityskill.api.db;

import io.github.mcoriax.mcidentityskill.api.model.SkillType;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The persistence contract every storage backend implements.
 *
 * <p>Five backends satisfy it — SQLite, MySQL, PostgreSQL, MongoDB, and the
 * MCIdentity central REST server — so callers never see which one is
 * configured. Mirrors {@code IMCIdentityRuneDB} in MCIdentityRune.</p>
 *
 * <p>Every slot operation is keyed by an <strong>identity</strong> UUID, never a
 * player UUID. A player wearing a different identity has different skills
 * equipped, and the signature is where that distinction is enforced.</p>
 *
 * <p>A slot stores the skill <strong>item</strong> itself, serialised to Base64,
 * rather than a reference into a registry. The item is the record: it already
 * carries the skill code, profession, cooldown, and texture in its persistent
 * data container, so storing it whole means an equipped skill cannot drift out
 * of sync with a separate table.</p>
 *
 * <p>Failure semantics: reads resolve to their neutral fallback (an empty map)
 * after logging, and writes complete normally after logging, so a briefly
 * unreachable database never breaks the game. Only {@link #initializeSchema()}
 * completes exceptionally, because a server with no schema cannot store
 * anything.</p>
 */
public interface IMCIdentitySkillDB {

    /**
     * Creates this plugin's tables if they do not exist.
     *
     * <p>Idempotent: re-run on every start. Completes exceptionally on failure
     * so the caller can retry rather than run against a missing schema.</p>
     *
     * @return A future that completes when the schema is ready.
     */
    CompletableFuture<Void> initializeSchema();

    /**
     * Registers a skill type, ignoring the call if the code already exists.
     *
     * <p>The registry is the catalogue of what exists on the server. It is
     * separate from the equipped slots, which record what an identity wears.</p>
     *
     * @param systemCode  The unique skill code, lower-cased by the caller.
     * @param displayName The human facing name.
     * @param item        The Base64 item template, or null when the type has none.
     * @return A future that completes when registered.
     */
    CompletableFuture<Void> createSkill(String systemCode, String displayName, String item);

    /**
     * Retrieves every registered skill type.
     *
     * @return A future containing the registered types, empty on failure.
     */
    CompletableFuture<Collection<SkillType>> getSkills();

    /**
     * Retrieves the skills an identity has equipped.
     *
     * @param identityUuid The UUID of the identity.
     * @return A future containing a map of slot number to Base64 skill item,
     *         empty when the identity has equipped none.
     */
    CompletableFuture<Map<Integer, String>> getEquippedSkills(UUID identityUuid);

    /**
     * Equips a skill item into a slot, or clears the slot.
     *
     * <p>Other slots are never touched. Whether an <em>occupied</em> slot may be
     * overwritten or cleared is a policy decision made above this layer — the
     * backend performs whatever it is told, so an administrator retains a way
     * to correct a bad row.</p>
     *
     * @param identityUuid The UUID of the identity.
     * @param slot         The slot number.
     * @param skillItem    The Base64 serialised skill item, or null to clear.
     * @return A future that completes when saved.
     */
    CompletableFuture<Void> setEquippedSkill(UUID identityUuid, int slot, String skillItem);

    /**
     * Releases the backend's connections and worker threads.
     */
    void shutdown();
}
