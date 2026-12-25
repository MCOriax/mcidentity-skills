package io.github.mcoriax.mcidentityskills.common.db;

import io.github.mcengine.mclibs.common.MCLibsProvider;

/**
 * PostgreSQL storage.
 */
public class PostgreSQLDB extends AbstractSqlSkillDB {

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
    public PostgreSQLDB(String host, int port, String database, String username, String password,
                        boolean verifyTls) {
        super(4, "org.postgresql.Driver", MCLibsProvider.postgresqlUrl(host, port, database, verifyTls),
                username, password, "TEXT",
                "INSERT INTO identity_equipped_skills (player_uuid, skill_code, skill_item, slot_number) "
                        + "VALUES (?, ?, ?, ?) ON CONFLICT DO NOTHING");
    }
}
