package io.github.mcoriax.mcidentityskills.common;

import io.github.mcoriax.mcidentityskills.api.db.IMCIdentitySkillDB;
import io.github.mcoriax.mcidentityskills.common.central.MCIdentitySkillCentralServer;
import io.github.mcoriax.mcidentityskills.common.db.MongoDB;
import io.github.mcoriax.mcidentityskills.common.db.MySQLDB;
import io.github.mcoriax.mcidentityskills.common.db.PostgreSQLDB;
import io.github.mcoriax.mcidentityskills.common.db.SQLiteDB;

import java.util.Locale;
import java.util.Map;

/**
 * Creates the storage backend {@code database.type} names.
 */
public final class SkillStorageFactory {

    private static final String DEFAULT_NAME = "mcidentityskill";

    private SkillStorageFactory() {
    }

    /**
     * Creates a backend. Nothing is connected until its schema is initialized.
     *
     * @param type    The {@code database.type} value.
     * @param options The settings of that type, by config key.
     * @return The backend.
     * @throws IllegalArgumentException If the type is unknown or a setting cannot be used.
     */
    public static IMCIdentitySkillDB create(String type, Map<String, Object> options) {
        return switch (type.trim().toLowerCase(Locale.ROOT)) {
            case "sqlite" -> new SQLiteDB(text(options, "file", "mcidentityskill.db"));
            case "mysql", "mariadb" -> new MySQLDB(text(options, "host", "localhost"),
                    number(options, "port", 3306), text(options, "database", DEFAULT_NAME),
                    text(options, "username", "root"), text(options, "password", ""),
                    Boolean.parseBoolean(text(options, "ssl", "false")));
            case "postgresql", "postgres" -> new PostgreSQLDB(text(options, "host", "localhost"),
                    number(options, "port", 5432), text(options, "database", DEFAULT_NAME),
                    text(options, "username", "postgres"), text(options, "password", ""),
                    Boolean.parseBoolean(text(options, "ssl", "false")));
            case "mongodb", "mongo" -> new MongoDB(text(options, "uri", "mongodb://localhost:27017"),
                    text(options, "database", DEFAULT_NAME));
            case "central", "central_server" -> new MCIdentitySkillCentralServer(text(options, "url", ""),
                    text(options, "token", ""), number(options, "timeout_seconds", 10));
            default -> throw new IllegalArgumentException("Unknown database.type: " + type
                    + " (supported: sqlite, mysql, postgresql, mongodb, central)");
        };
    }

    private static String text(Map<String, Object> options, String key, String fallback) {
        Object value = options.get(key);
        return value == null ? fallback : value.toString();
    }

    private static int number(Map<String, Object> options, String key, int fallback) {
        return options.get(key) instanceof Number number ? number.intValue() : fallback;
    }
}
