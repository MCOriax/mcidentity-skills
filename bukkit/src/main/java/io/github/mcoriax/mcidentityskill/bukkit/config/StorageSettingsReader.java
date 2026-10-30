package io.github.mcoriax.mcidentityskill.bukkit.config;

import io.github.mcoriax.mcidentityskill.common.MCIdentitySkillStorageManager;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;

/**
 * Reads the {@code database} and {@code central_server} blocks of
 * {@code config.yml} into the settings the storage manager builds a backend
 * from.
 */
public final class StorageSettingsReader {

    private StorageSettingsReader() {
    }

    /**
     * The backend named by {@code database.type}.
     *
     * @param config The plugin configuration.
     * @return The backend type, {@code sqlite} by default.
     */
    public static String type(FileConfiguration config) {
        return config.getString("database.type", "sqlite");
    }

    /**
     * Reads every backend's connection settings.
     *
     * @param config     The plugin configuration.
     * @param dataFolder The plugin's data folder, which a relative SQLite file
     *                   name resolves against.
     * @return The settings.
     */
    public static MCIdentitySkillStorageManager.Settings read(FileConfiguration config, File dataFolder) {
        return new MCIdentitySkillStorageManager.Settings(
                new File(dataFolder,
                        config.getString("database.sqlite.file", "mcidentityskill.db")).getAbsolutePath(),
                config.getString("database.mysql.host", "localhost"),
                config.getInt("database.mysql.port", 3306),
                config.getString("database.mysql.database", "mcidentityskill"),
                config.getString("database.mysql.username", "root"),
                config.getString("database.mysql.password", ""),
                config.getString("database.mongodb.uri", "mongodb://localhost:27017"),
                config.getString("database.mongodb.database", "mcidentityskill"),
                config.getString("central_server.url", ""),
                config.getString("central_server.token", ""),
                config.getInt("central_server.timeout_seconds", 10));
    }
}
