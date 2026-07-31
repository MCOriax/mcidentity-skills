package io.github.mcoriax.mcidentityskill.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * MySQL and MariaDB implementation of the skill persistence contract.
 *
 * <p>For networks that already run a MySQL-compatible server. The driver ships
 * with SpigotMC, PaperMC, and Folia, so nothing extra has to be installed.</p>
 *
 * <p>Only the dialect-specific statements live here; every query is inherited
 * from {@link AbstractSqlSkillDB}.</p>
 */
public class MySQLDB extends AbstractSqlSkillDB {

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
    public MySQLDB(String host, int port, String database, String username, String password) {
        super(4, "MCIdentitySkill-MySQL");
        this.url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8";
        this.username = username;
        this.password = password;
        loadDriver("com.mysql.cj.jdbc.Driver");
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
            "CREATE TABLE IF NOT EXISTS identity_skills (id INT PRIMARY KEY AUTO_INCREMENT, system_code VARCHAR(255) UNIQUE NOT NULL, display_name VARCHAR(255) NOT NULL, item LONGTEXT)",
            "CREATE TABLE IF NOT EXISTS identity_equipped_skills (identity_uuid VARCHAR(36) NOT NULL, slot_number INT NOT NULL, skill_item LONGTEXT NOT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY (identity_uuid, slot_number))"
        };
    }

    /** {@inheritDoc} */
    @Override
    protected String insertSkillIgnoreSql() {
        return "INSERT IGNORE INTO identity_skills (system_code, display_name, item) VALUES (?, ?, ?)";
    }

    /** {@inheritDoc} */
    @Override
    protected String upsertEquippedSkillSql() {
        return "INSERT INTO identity_equipped_skills (identity_uuid, skill_item, slot_number) "
             + "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE skill_item = VALUES(skill_item)";
    }
}
