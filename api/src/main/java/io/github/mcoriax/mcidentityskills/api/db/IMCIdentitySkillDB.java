package io.github.mcoriax.mcidentityskills.api.db;

import io.github.mcoriax.mcidentityskills.api.model.EquipResult;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The persistence contract every storage backend implements.
 *
 * <p>Five backends satisfy it — SQLite, MySQL, PostgreSQL, MongoDB, and the
 * MCIdentity central REST server — so callers never see which one is
 * configured.</p>
 *
 * <p>Every slot operation is keyed by the player's own UUID.</p>
 *
 * <p>A slot stores the skill <strong>item</strong> itself, serialised to Base64,
 * rather than a reference into a registry. The item is the record: it already
 * carries the skill code, profession, cooldown, and texture in its persistent
 * data container, so storing it whole means an equipped skill cannot drift out
 * of sync with a separate table.</p>
 *
 * <p>A future completes exceptionally when the backend failed. No failure is
 * reported as an empty result, because a caller that took "could not read" for
 * "nothing equipped" would offer a slot that is taken.</p>
 */
public interface IMCIdentitySkillDB {

    /**
     * Creates this plugin's tables if they do not exist.
     *
     * <p>Idempotent: re-run on every start.</p>
     *
     * @return A future that completes when the schema is ready.
     */
    CompletableFuture<Void> initializeSchema();

    /**
     * Retrieves the skills a player has equipped.
     *
     * @param playerUuid The UUID of the player.
     * @return A future containing a map of slot number to Base64 skill item,
     *         empty when the player has equipped none.
     */
    CompletableFuture<Map<Integer, String>> getEquippedSkills(UUID playerUuid);

    /**
     * Stores a skill item in a slot that is still free, when the player holds the
     * skill in no other slot. The storage decides both, so this holds between servers.
     *
     * @param playerUuid The UUID of the player.
     * @param slot       The slot number.
     * @param skillCode  The lower-cased code of the skill.
     * @param skillItem  The Base64 serialised skill item.
     * @return A future holding {@link EquipResult#EQUIPPED} when the item was stored,
     *         otherwise {@link EquipResult#SLOT_OCCUPIED} or {@link EquipResult#DUPLICATE_SKILL}.
     */
    CompletableFuture<EquipResult> equipSkill(UUID playerUuid, int slot, String skillCode, String skillItem);

    /**
     * Releases the backend's connections and worker threads.
     */
    void shutdown();
}
