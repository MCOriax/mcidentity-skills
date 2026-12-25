package io.github.mcoriax.mcidentityskills.common.db;

import io.github.mcoriax.mcidentity.common.db.DatabaseWorker;
import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskills.api.model.EquipResult;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

/**
 * The equipped-skill storage shared by every SQL dialect.
 *
 * <p>A dialect supplies only its driver, its connection details, the column type
 * that holds a serialised item, and its insert statement. Every value is bound,
 * never formatted into a statement.</p>
 */
abstract class AbstractSqlSkillDB implements IMCIdentitySkillDB {

    private static final Logger LOGGER = Logger.getLogger(AbstractSqlSkillDB.class.getName());

    private final DatabaseWorker worker;
    private final String url;
    private final String username;
    private final String password;
    private final String itemColumnType;
    private final String insertSql;

    /**
     * Creates the shared storage.
     *
     * @param poolSize       The number of worker threads.
     * @param driver         The JDBC driver class name.
     * @param url            The JDBC URL.
     * @param username       The database user, or null when the database has none.
     * @param password       The password, or null when the database has none.
     * @param itemColumnType The column type for a serialised item, which runs to kilobytes.
     * @param insertSql      The dialect's insert that skips a taken slot and a skill
     *                       already held, bound with player_uuid, skill_code,
     *                       skill_item and slot_number.
     */
    AbstractSqlSkillDB(int poolSize, String driver, String url, String username, String password,
                       String itemColumnType, String insertSql) {
        // JDBC never throws the handled type, so every failure reaches the caller.
        this.worker = new DatabaseWorker(poolSize, "MCIdentitySkills-" + getClass().getSimpleName(),
                LOGGER, IOException.class);
        this.url = url;
        this.username = username;
        this.password = password;
        this.itemColumnType = itemColumnType;
        this.insertSql = insertSql;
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
                        + "slot_number INT NOT NULL, skill_code VARCHAR(128) NOT NULL, "
                        + "skill_item " + itemColumnType + " NOT NULL, "
                        + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                        + "PRIMARY KEY (player_uuid, slot_number), UNIQUE (player_uuid, skill_code))"),
                "Failed to initialize the skill database schema");
    }

    @Override
    public CompletableFuture<Map<Integer, String>> getEquippedSkills(UUID playerUuid) {
        return worker.read(null, () -> readSlots(playerUuid));
    }

    private Map<Integer, String> readSlots(UUID playerUuid) throws SQLException {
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
    }

    @Override
    public CompletableFuture<EquipResult> equipSkill(UUID playerUuid, int slot, String skillCode, String skillItem) {
        return worker.read(null, () -> {
            if (update(insertSql, playerUuid.toString(), skillCode, skillItem, slot) > 0) {
                return EquipResult.EQUIPPED;
            }
            return readSlots(playerUuid).containsKey(slot) ? EquipResult.SLOT_OCCUPIED : EquipResult.DUPLICATE_SKILL;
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
