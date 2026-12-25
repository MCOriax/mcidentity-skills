package io.github.mcoriax.mcidentityskills.common.db;

import io.github.mcengine.mclibs.common.MCLibsProvider;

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
     * @param verifyTls Whether to refuse a server without a valid certificate.
     */
    public MySQLDB(String host, int port, String database, String username, String password,
                   boolean verifyTls) {
        super(4, "com.mysql.cj.jdbc.Driver", MCLibsProvider.mysqlUrl(host, port, database, verifyTls),
                username, password, "LONGTEXT",
                "INSERT IGNORE INTO identity_equipped_skills (player_uuid, skill_code, skill_item, slot_number) "
                        + "VALUES (?, ?, ?, ?)");
    }
}
