package io.github.mcoriax.mcidentityskills.common.db;

/**
 * MySQL and MariaDB storage.
 */
public class MySQLDB extends AbstractSqlSkillDB {

    /**
     * Creates the storage.
     *
     * @param host     The server host.
     * @param port     The server port.
     * @param database The database name.
     * @param username The user name.
     * @param password The password.
     */
    public MySQLDB(String host, int port, String database, String username, String password) {
        super(4, "com.mysql.cj.jdbc.Driver", "jdbc:mysql://" + host + ":" + port + "/" + database
                        + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8",
                username, password, "LONGTEXT",
                "INSERT IGNORE INTO identity_equipped_skills (player_uuid, skill_item, slot_number) "
                        + "VALUES (?, ?, ?)");
    }
}
