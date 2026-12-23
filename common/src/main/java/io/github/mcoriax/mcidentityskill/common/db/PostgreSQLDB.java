package io.github.mcoriax.mcidentityskill.common.db;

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
     */
    public PostgreSQLDB(String host, int port, String database, String username, String password) {
        super(4, "org.postgresql.Driver", "jdbc:postgresql://" + host + ":" + port + "/" + database,
                username, password, "TEXT",
                "INSERT INTO identity_equipped_skills (player_uuid, skill_item, slot_number) "
                        + "VALUES (?, ?, ?) ON CONFLICT (player_uuid, slot_number) "
                        + "DO UPDATE SET skill_item = EXCLUDED.skill_item");
    }
}
