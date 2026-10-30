package io.github.mcoriax.mcidentityskill.common.db;

import io.github.mcoriax.mcidentityskill.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskill.api.model.SkillType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

/**
 * Base class for JDBC-backed {@link IMCIdentitySkillDB} implementations.
 *
 * <p>All query logic shared by the SQLite, MySQL, and PostgreSQL backends lives
 * here; concrete subclasses supply only their connection and the handful of
 * statements whose syntax genuinely differs (schema DDL and the upsert). Every
 * operation runs asynchronously on a dedicated daemon executor and opens a
 * short-lived connection, so no external connection pool is required and the
 * game thread is never blocked.</p>
 *
 * <p>Mirrors {@code AbstractSqlRuneDB} in MCIdentityRune, with one structural
 * difference: runes reference a registry table by id, whereas a slot here holds
 * the serialised item itself, so there is no second table and no foreign key.</p>
 *
 * <p>Failure semantics: reads resolve to their neutral fallback after logging
 * and writes complete normally after logging, while
 * {@link #initializeSchema()} completes exceptionally so callers can retry.</p>
 */
public abstract class AbstractSqlSkillDB implements IMCIdentitySkillDB {

    /**
     * Logger for connection and statement failures.
     */
    private static final Logger LOGGER = Logger.getLogger(AbstractSqlSkillDB.class.getName());

    /**
     * The worker pool running every database operation off the game thread.
     */
    private final DatabaseTasks tasks;

    /**
     * Creates the backend with its own asynchronous executor.
     *
     * @param poolSize The number of worker threads. SQLite must use 1 so file
     *                 writes never contend; client-server databases may use more.
     * @param poolName The base name given to the worker threads.
     */
    protected AbstractSqlSkillDB(int poolSize, String poolName) {
        this.tasks = new DatabaseTasks(poolSize, poolName, LOGGER, SqlFailure.class);
    }

    /**
     * Opens a new connection to the database.
     *
     * @return The open connection; the caller closes it after the operation.
     * @throws SQLException If the connection cannot be established.
     */
    protected abstract Connection openConnection() throws SQLException;

    /**
     * Registers a JDBC driver class, logging a warning when it is missing so
     * misconfigured servers get an actionable message instead of a later
     * "no suitable driver" failure.
     *
     * @param driverClassName The fully qualified driver class name.
     */
    protected static void loadDriver(String driverClassName) {
        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException e) {
            LOGGER.warning("JDBC driver " + driverClassName
                    + " is not on the classpath; database calls will fail until it is provided");
        }
    }

    // --- Dialect hooks ---

    /**
     * Supplies the ordered DDL statements creating this plugin's schema.
     *
     * @return The dialect-specific schema statements.
     */
    protected abstract String[] schemaStatements();

    /**
     * Decides whether a schema statement failure may be ignored, e.g. a
     * "type already exists" error on re-run.
     *
     * @param e The schema failure.
     * @return True when initialization should continue past the failure.
     */
    protected boolean isIgnorableSchemaError(SQLException e) {
        return false;
    }

    /**
     * Supplies the insert-if-absent statement for skill types with
     * (system_code, display_name, item) parameters.
     *
     * @return The dialect-specific SQL.
     */
    protected abstract String insertSkillIgnoreSql();

    /**
     * Supplies the equipped-skill upsert with (identity_uuid, skill_item,
     * slot_number) parameters.
     *
     * @return The dialect-specific SQL.
     */
    protected abstract String upsertEquippedSkillSql();

    // --- IMCIdentitySkillDB ---

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return tasks.run(() -> {
            try (Connection conn = openConnection()) {
                createSchema(conn);
            } catch (SQLException e) {
                throw new IllegalStateException("Failed to initialize the skill database schema", e);
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> createSkill(String systemCode, String displayName, String item) {
        return write(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(insertSkillIgnoreSql())) {
                ps.setString(1, systemCode);
                ps.setString(2, displayName);
                ps.setString(3, item);
                ps.executeUpdate();
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Collection<SkillType>> getSkills() {
        return read(Collections.emptyList(), conn -> {
            List<SkillType> skills = new ArrayList<>();
            String sql = "SELECT system_code, display_name, item FROM identity_skills";
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    skills.add(new StoredSkillType(rs.getString("system_code"),
                            rs.getString("display_name"), rs.getString("item")));
                }
            }
            return skills;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Map<Integer, String>> getEquippedSkills(UUID identityUuid) {
        return read(Collections.emptyMap(), conn -> {
            String sql = "SELECT slot_number, skill_item FROM identity_equipped_skills "
                       + "WHERE identity_uuid = ?";
            Map<Integer, String> slots = new HashMap<>();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, identityUuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        slots.put(rs.getInt("slot_number"), rs.getString("skill_item"));
                    }
                }
            }
            return slots;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> setEquippedSkill(UUID identityUuid, int slot, String skillItem) {
        return write(conn -> {
            if (skillItem == null) {
                String sql = "DELETE FROM identity_equipped_skills "
                           + "WHERE identity_uuid = ? AND slot_number = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, identityUuid.toString());
                    ps.setInt(2, slot);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(upsertEquippedSkillSql())) {
                    ps.setString(1, identityUuid.toString());
                    ps.setString(2, skillItem);
                    ps.setInt(3, slot);
                    ps.executeUpdate();
                }
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        tasks.shutdown();
    }

    // --- Internal helpers ---

    /**
     * Runs the dialect's schema statements in order, skipping the failures the
     * dialect declares ignorable.
     *
     * @param conn The open connection.
     * @throws SQLException If a statement fails and is not ignorable.
     */
    private void createSchema(Connection conn) throws SQLException {
        for (String sql : schemaStatements()) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.executeUpdate();
            } catch (SQLException e) {
                if (!isIgnorableSchemaError(e)) {
                    throw e;
                }
            }
        }
    }

    /**
     * Runs a connection-scoped write asynchronously, logging any SQL failure
     * without failing the returned future.
     *
     * @param action The action to run with an open connection.
     * @return A future that completes once the write finishes.
     */
    private CompletableFuture<Void> write(SqlConsumer action) {
        return tasks.write(() -> withConnection(conn -> {
            action.accept(conn);
            return null;
        }));
    }

    /**
     * Supplies a connection-scoped read asynchronously, returning a fallback on
     * failure.
     *
     * @param fallback The value to return if the read fails.
     * @param action   The action that produces the result from an open connection.
     * @param <T>      The result type.
     * @return A future that completes with the result, or the fallback on failure.
     */
    private <T> CompletableFuture<T> read(T fallback, SqlFunction<T> action) {
        return tasks.read(fallback, () -> withConnection(action));
    }

    /**
     * Runs an action on a fresh connection, closing it afterwards.
     *
     * @param action The action.
     * @param <T>    The result type.
     * @return The action's result.
     * @throws SqlFailure If the connection or a statement fails.
     */
    private <T> T withConnection(SqlFunction<T> action) {
        try (Connection conn = openConnection()) {
            return action.apply(conn);
        } catch (SQLException e) {
            throw new SqlFailure(e);
        }
    }

    /**
     * A SQL failure carried out of a connection-scoped action, so the shared
     * pool can log it as this backend's driver failure.
     */
    private static final class SqlFailure extends RuntimeException {

        /**
         * @param cause The SQL failure.
         */
        SqlFailure(SQLException cause) {
            super(cause.getMessage(), cause);
        }
    }

    /**
     * A connection-scoped action that may throw a SQL failure.
     */
    @FunctionalInterface
    protected interface SqlConsumer {
        /**
         * Runs the action.
         *
         * @param connection The open connection.
         * @throws SQLException If the statement fails.
         */
        void accept(Connection connection) throws SQLException;
    }

    /**
     * A connection-scoped action producing a result, which may throw a SQL failure.
     *
     * @param <T> The result type.
     */
    @FunctionalInterface
    protected interface SqlFunction<T> {
        /**
         * Produces the result.
         *
         * @param connection The open connection.
         * @return The result.
         * @throws SQLException If the statement fails.
         */
        T apply(Connection connection) throws SQLException;
    }
}
