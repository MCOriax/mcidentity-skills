package io.github.mcoriax.mcidentityskill.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * PostgreSQL implementation of the skill persistence contract.
 *
 * <p>For networks that prefer PostgreSQL. The driver is bundled inside the
 * plugin jar, so no separate download is required.</p>
 *
 * <p>Only the dialect-specific statements live here; every query is inherited
 * from {@link AbstractSqlSkillDB}.</p>
 */
public class PostgreSQLDB extends AbstractSqlSkillDB {

    /**
     * The JDBC connection URL.
     */
    private final String url;

    /**
     * The database user.
     */
    private final String username;

    /**
     * The database password.
     */
    private final String password;

    /**
     * @param host     The database host.
     * @param port     The database port.
     * @param database The database name.
     * @param username The database user.
     * @param password The database password.
     */
    public PostgreSQLDB(String host, int port, String database, String username, String password) {
        super(4, "MCIdentitySkill-PostgreSQL");
        this.url = "jdbc:postgresql://" + host + ":" + port + "/" + database;
        this.username = username;
        this.password = password;
        loadDriver("org.postgresql.Driver");
    }

    /** {@inheritDoc} */
    @Override
    protected Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /** {@inheritDoc} */
    @Override
    protected String[] schemaStatements() {
        return new String[] {
            "CREATE TABLE IF NOT EXISTS identity_skills (id SERIAL PRIMARY KEY, system_code VARCHAR(255) UNIQUE NOT NULL, display_name VARCHAR(255) NOT NULL, item TEXT)",
            "CREATE TABLE IF NOT EXISTS identity_equipped_skills (identity_uuid VARCHAR(36) NOT NULL, slot_number INT NOT NULL, skill_item TEXT NOT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY (identity_uuid, slot_number))"
        };
    }

    /** {@inheritDoc} */
    @Override
    protected String insertSkillIgnoreSql() {
        return "INSERT INTO identity_skills (system_code, display_name, item) VALUES (?, ?, ?) ON CONFLICT (system_code) DO NOTHING";
    }

    /** {@inheritDoc} */
    @Override
    protected String upsertEquippedSkillSql() {
        return "INSERT INTO identity_equipped_skills (identity_uuid, skill_item, slot_number) "
             + "VALUES (?, ?, ?) ON CONFLICT (identity_uuid, slot_number) "
             + "DO UPDATE SET skill_item = EXCLUDED.skill_item";
    }
}
