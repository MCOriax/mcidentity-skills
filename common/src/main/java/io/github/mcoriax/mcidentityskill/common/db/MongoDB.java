package io.github.mcoriax.mcidentityskill.common.db;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import io.github.mcoriax.mcidentity.common.db.DatabaseWorker;
import io.github.mcoriax.mcidentityskill.api.db.IMCIdentitySkillDB;
import org.bson.Document;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

/**
 * MongoDB storage: one document per player, holding an {@code equipped_skills}
 * sub-document of slot number to Base64 item.
 */
public class MongoDB implements IMCIdentitySkillDB {

    private static final String SLOTS_FIELD = "equipped_skills";

    private final MongoClient client;
    private final MongoCollection<Document> equipped;
    private final DatabaseWorker worker = new DatabaseWorker(4, "MCIdentitySkills-MongoDB",
            Logger.getLogger(MongoDB.class.getName()), RuntimeException.class);

    /**
     * Creates the storage.
     *
     * @param uri          The MongoDB connection URI.
     * @param databaseName The database name.
     */
    public MongoDB(String uri, String databaseName) {
        this.client = MongoClients.create(uri);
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
        return worker.read(Collections.emptyMap(), () -> {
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
        });
    }

    @Override
    public CompletableFuture<Void> setEquippedSkill(UUID playerUuid, int slot, String skillItem) {
        // One field rather than the whole sub-document, so a concurrent write to
        // another slot cannot be lost.
        String field = SLOTS_FIELD + "." + slot;
        return worker.write(() -> equipped.updateOne(Filters.eq("_id", playerUuid.toString()),
                skillItem == null ? Updates.unset(field) : Updates.set(field, skillItem),
                new UpdateOptions().upsert(skillItem != null)));
    }

    @Override
    public void shutdown() {
        worker.shutdown();
        client.close();
    }
}
