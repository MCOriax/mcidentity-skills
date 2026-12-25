package io.github.mcoriax.mcidentityskills.common.db;

/**
 * SQLite storage, the default. One worker thread, because SQLite allows a single writer.
 */
public class SQLiteDB extends AbstractSqlSkillDB {

    /**
     * Creates the storage.
     *
     * @param file The path of the database file.
     */
    public SQLiteDB(String file) {
        super(1, "org.sqlite.JDBC", "jdbc:sqlite:" + file, null, null, "TEXT",
                "INSERT OR IGNORE INTO identity_equipped_skills (player_uuid, skill_code, skill_item, slot_number) "
                        + "VALUES (?, ?, ?, ?)");
    }
}
