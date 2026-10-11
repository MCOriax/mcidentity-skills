package io.github.mcoriax.mcidentityskill.common;

import io.github.mcoriax.mcidentityskill.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskill.common.db.MySQLDB;
import io.github.mcoriax.mcidentityskill.common.db.PostgreSQLDB;
import io.github.mcoriax.mcidentityskill.common.central.MCIdentitySkillCentralServer;
import io.github.mcoriax.mcidentityskill.common.db.MongoDB;
import io.github.mcoriax.mcidentityskill.common.db.SQLiteDB;

import java.util.Locale;

/**
 * Builds the storage backend named in {@code config.yml}.
 *
 * <p>Mirrors {@code MCIdentityRuneManager} in MCIdentityRune. An unknown type
 * falls back to SQLite rather than refusing to start, because a typo in the
 * config should not take a server offline — the fallback is logged by the
 * caller so it is not silent.</p>
 */
public final class MCIdentitySkillStorageManager {

    private MCIdentitySkillStorageManager() {
    }

    /**
     * Creates the backend for a storage type.
     *
     * @param type     The configured {@code database.type}, any casing.
     * @param settings The resolved connection settings.
     * @return The backend, defaulting to SQLite for an unknown type.
     */
    public static IMCIdentitySkillDB create(String type, Settings settings) {
        String normalised = type == null ? "sqlite" : type.trim().toLowerCase(Locale.ROOT);
        return switch (normalised) {
            case "mysql" -> new MySQLDB(settings.host(), settings.port(), settings.database(),
                    settings.username(), settings.password());
            case "postgresql", "postgres" -> new PostgreSQLDB(settings.host(), settings.port(),
                    settings.database(), settings.username(), settings.password());
            case "mongodb", "mongo" -> new MongoDB(settings.mongoUri(), settings.mongoDatabase());
            case "central" -> createCentral(settings);
            default -> new SQLiteDB(settings.sqliteFile());
        };
    }

    /**
     * Builds the central server backend. Its HTTP transport is provided by the
     * core plugin, so a core older than 4.7.0 does not have the class and the
     * link failure is reported as a configuration problem instead of a crash.
     *
     * @param settings The resolved connection settings.
     * @return The central server backend.
     * @throws IllegalStateException If the installed core plugin is too old to provide the transport.
     */
    private static IMCIdentitySkillDB createCentral(Settings settings) {
        try {
            return new MCIdentitySkillCentralServer(
                    settings.centralUrl(), settings.centralToken(), settings.centralTimeoutSeconds());
        } catch (LinkageError e) {
            throw new IllegalStateException("Database type central needs MCIdentity 4.7.0 or newer", e);
        }
    }

    /**
     * The connection settings a backend may need, gathered from the config.
     *
     * @param sqliteFile The absolute path of the SQLite file.
     * @param host       The database host.
     * @param port       The database port.
     * @param database   The database name.
     * @param username   The database user.
     * @param password   The database password.
     * @param mongoUri   The MongoDB connection URI.
     * @param mongoDatabase The MongoDB database name.
     * @param centralUrl The base URL of the central server.
     * @param centralToken The bearer token for the central server.
     * @param centralTimeoutSeconds The central server request timeout.
     */
    public record Settings(String sqliteFile, String host, int port, String database,
                           String username, String password,
                           String mongoUri, String mongoDatabase,
                           String centralUrl, String centralToken, int centralTimeoutSeconds) {
    }
}
