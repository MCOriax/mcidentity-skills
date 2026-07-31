package io.github.mcoriax.mcidentityskill.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * SQLite implementation of the skill persistence contract.
 *
 * <p>The default backend: a zero-configuration local file, so a standalone server
 * works with no external database at all. The pool is fixed at one worker
 * because SQLite serialises writes and concurrent connections only contend.</p>
 *
 * <p>Only the dialect-specific statements live here; every query is inherited
 * from {@link AbstractSqlSkillDB}.</p>
 */
public class SQLiteDB extends AbstractSqlSkillDB {

    /**
     * The absolute path of the database file.
     */
    private final String file;

    /**
     * @param file The absolute path of the SQLite database file.
     */
    public SQLiteDB(String file) {
        super(1, "MCIdentitySkill-SQLite");
        this.file = file;
        loadDriver("org.sqlite.JDBC");
    }

    /** {@inheritDoc} */
    @Override
    protected Connection openConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + file);
    }

    /** {@inheritDoc} */
    @Override
    protected String[] schemaStatements() {
        return new String[] {
            "CREATE TABLE IF NOT EXISTS identity_skills (id INTEGER PRIMARY KEY AUTOINCREMENT, system_code VARCHAR(255) UNIQUE NOT NULL, display_name VARCHAR(255) NOT NULL, item TEXT)",
            "CREATE TABLE IF NOT EXISTS identity_equipped_skills (identity_uuid VARCHAR(36) NOT NULL, slot_number INT NOT NULL, skill_item TEXT NOT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY (identity_uuid, slot_number))"
        };
    }

    /** {@inheritDoc} */
    @Override
    protected String insertSkillIgnoreSql() {
        return "INSERT OR IGNORE INTO identity_skills (system_code, display_name, item) VALUES (?, ?, ?)";
    }

    /** {@inheritDoc} */
    @Override
    protected String upsertEquippedSkillSql() {
        return "INSERT OR REPLACE INTO identity_equipped_skills "
             + "(identity_uuid, skill_item, slot_number) VALUES (?, ?, ?)";
    }
}
