package io.github.mcoriax.mcidentityskill.common.db;

import io.github.mcoriax.mcidentity.common.db.DatabaseWorker;
import io.github.mcoriax.mcidentityskill.api.db.IMCIdentitySkillDB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

/**
 * The equipped-skill storage shared by every SQL dialect.
 *
 * <p>A dialect supplies only its driver, its connection details, the column type
 * that holds a serialised item, and its upsert statement. Every value is bound,
 * never formatted into a statement.</p>
 */
abstract class AbstractSqlSkillDB implements IMCIdentitySkillDB {

    private static final Logger LOGGER = Logger.getLogger(AbstractSqlSkillDB.class.getName());

    private final DatabaseWorker worker;
    private final String url;
    private final String username;
    private final String password;
    private final String itemColumnType;
    private final String upsertSql;

    /**
     * Creates the shared storage.
     *
     * @param poolSize       The number of worker threads.
     * @param driver         The JDBC driver class name.
     * @param url            The JDBC URL.
     * @param username       The database user, or null when the database has none.
     * @param password       The password, or null when the database has none.
     * @param itemColumnType The column type for a serialised item, which runs to kilobytes.
     * @param upsertSql      The dialect's insert-or-replace statement, bound with
     *                       player_uuid, skill_item and slot_number.
     */
    AbstractSqlSkillDB(int poolSize, String driver, String url, String username, String password,
                       String itemColumnType, String upsertSql) {
        this.worker = new DatabaseWorker(poolSize, "MCIdentitySkills-" + getClass().getSimpleName(),
                LOGGER, SQLException.class);
        this.url = url;
        this.username = username;
        this.password = password;
        this.itemColumnType = itemColumnType;
        this.upsertSql = upsertSql;
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            LOGGER.warning("JDBC driver " + driver
                    + " is not on the classpath; database calls will fail until it is provided");
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    @Override
    public CompletableFuture<Void> initializeSchema() {
        return worker.writeOrThrow(() -> update(
                "CREATE TABLE IF NOT EXISTS identity_equipped_skills (player_uuid VARCHAR(36) NOT NULL, "
                        + "slot_number INT NOT NULL, skill_item " + itemColumnType + " NOT NULL, "
                        + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                        + "PRIMARY KEY (player_uuid, slot_number))"),
                "Failed to initialize the skill database schema");
    }

    @Override
    public CompletableFuture<Map<Integer, String>> getEquippedSkills(UUID playerUuid) {
        return worker.read(Collections.emptyMap(), () -> {
            Map<Integer, String> slots = new HashMap<>();
            try (Connection connection = openConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT slot_number, skill_item FROM identity_equipped_skills WHERE player_uuid = ?")) {
                statement.setString(1, playerUuid.toString());
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        slots.put(rows.getInt("slot_number"), rows.getString("skill_item"));
                    }
                }
            }
            return slots;
        });
    }

    @Override
    public CompletableFuture<Void> setEquippedSkill(UUID playerUuid, int slot, String skillItem) {
        return worker.write(() -> {
            if (skillItem == null) {
                update("DELETE FROM identity_equipped_skills WHERE player_uuid = ? AND slot_number = ?",
                        playerUuid.toString(), slot);
            } else {
                update(upsertSql, playerUuid.toString(), skillItem, slot);
            }
        });
    }

    @Override
    public void shutdown() {
        worker.shutdown();
    }

    private int update(String sql, Object... values) throws SQLException {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }
            return statement.executeUpdate();
        }
    }
}
