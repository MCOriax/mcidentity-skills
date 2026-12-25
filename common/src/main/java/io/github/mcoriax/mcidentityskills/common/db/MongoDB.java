package io.github.mcoriax.mcidentityskills.common.db;

import com.mongodb.ConnectionString;
import com.mongodb.ErrorCategory;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import io.github.mcoriax.mcidentity.common.db.DatabaseWorker;
import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
import org.bson.Document;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * MongoDB storage: one document per player, holding an {@code equipped_skills}
 * sub-document of slot number to Base64 item, and the codes of those skills in
 * {@code skill_codes}.
 */
public class MongoDB implements IMCIdentitySkillDB {

    private static final String SLOTS_FIELD = "equipped_skills";
    private static final String CODES_FIELD = "skill_codes";

    private final MongoClient client;
    private final MongoCollection<Document> equipped;
    // The driver never throws the handled type, so every failure reaches the caller.
    private final DatabaseWorker worker = new DatabaseWorker(4, "MCIdentitySkills-MongoDB",
            Logger.getLogger(MongoDB.class.getName()), IOException.class);

    /**
     * Creates the storage.
     *
     * @param uri          The MongoDB connection URI.
     * @param databaseName The database name.
     */
    public MongoDB(String uri, String databaseName) {
        // A connection that stopped answering must not hold a worker thread. The URI may set its own limit.
        this.client = MongoClients.create(MongoClientSettings.builder()
                .applyToSocketSettings(socket -> socket.readTimeout(30, TimeUnit.SECONDS))
                .applyConnectionString(new ConnectionString(uri)).build());
        this.equipped = client.getDatabase(databaseName).getCollection("identity_equipped_skills");
    }

    /**
     * The collection is keyed by {@code _id}, which needs no schema. Reading from it
     * still means an unreachable server surfaces at startup.
     */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return worker.writeOrThrow(equipped::estimatedDocumentCount, "MongoDB cannot be reached");
    }

    @Override
    public CompletableFuture<Map<Integer, String>> getEquippedSkills(UUID playerUuid) {
        return worker.read(null, () -> readSlots(playerUuid));
    }

    private Map<Integer, String> readSlots(UUID playerUuid) {
        Map<Integer, String> slots = new HashMap<>();
        Document player = equipped.find(Filters.eq("_id", playerUuid.toString())).first();
        if (player != null && player.get(SLOTS_FIELD) instanceof Document stored) {
            stored.forEach((slot, item) -> {
                if (item instanceof String skillItem) {
                    slots.put(Integer.valueOf(slot), skillItem);
                }
            });
        }
        return slots;
    }

    @Override
    public CompletableFuture<EquipResult> equipSkill(UUID playerUuid, int slot, String skillCode, String skillItem) {
        // One field rather than the whole sub-document, so a concurrent write to
        // another slot cannot be lost.
        String field = SLOTS_FIELD + "." + slot;
        return worker.read(null, () -> {
            try {
                equipped.updateOne(Filters.and(Filters.eq("_id", playerUuid.toString()), Filters.exists(field, false),
                                Filters.ne(CODES_FIELD, skillCode)),
                        Updates.combine(Updates.set(field, skillItem), Updates.push(CODES_FIELD, skillCode)),
                        new UpdateOptions().upsert(true));
                return EquipResult.EQUIPPED;
            } catch (MongoWriteException e) {
                // A taken slot or a held skill does not match, so the upsert tries to insert the player again.
                if (e.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
                    return readSlots(playerUuid).containsKey(slot)
                            ? EquipResult.SLOT_OCCUPIED : EquipResult.DUPLICATE_SKILL;
                }
                throw e;
            }
        });
    }

    @Override
    public void shutdown() {
        worker.shutdown();
        client.close();
    }
}
