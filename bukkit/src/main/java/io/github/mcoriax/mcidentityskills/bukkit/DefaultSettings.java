package io.github.mcoriax.mcidentityskills.bukkit;

/** Every setting of this plugin with its default. The database of MCLibs holds what differs. */
public final class DefaultSettings {

    /** YAML with a comment above each setting, which the AI reads. */
    public static final String YAML = """
        # What players are told in the chat. A change counts without a restart.
        alerts:
          # true or false: they were given a skill item.
          skill_received: true

        # Storage backend for equipped skills.
        # type: sqlite (default, zero configuration local file), mysql, postgresql,
        # mongodb, or central (the MCIdentity central REST server configured below).
        #
        # A skill item still carries its own data in its persistent data container.
        # This database records only which item a player has equipped in which slot,
        # stored as Base64 so the item survives the round trip intact.
        database:
          type: sqlite
          sqlite:
            # File name inside the plugin data folder
            file: "mcidentityskill.db"
          mysql:
            host: "localhost"
            port: 3306
            database: "mcidentityskill"
            username: "root"
            password: "password"
            # false encrypts the connection when the server can. true also refuses a server
            # without a valid certificate for the host above; use it for a remote database.
            ssl: false
          postgresql:
            host: "localhost"
            port: 5432
            database: "mcidentityskill"
            username: "postgres"
            password: "password"
            # As for mysql.
            ssl: false
          mongodb:
            uri: "mongodb://localhost:27017"
            database: "mcidentityskill"

        # Central server owning all equipped-skill data, used when database.type is
        # "central". Every game server on the network points at the same deployment.
        central_server:
          # Base URL of the central server (no trailing slash). https only, except http to this machine
          url: "https://server.com"
          # An issued key of the central server (mcc_...), recommended: one per game server, with
          # only the scope it needs. The master key (MCCENTRAL_SERVER_API_KEY) works too.
          token: ""
          # HTTP request timeout in seconds
          timeout_seconds: 10

        # Every skill item carries a seal, so a player in creative mode cannot make one.
        skill_items:
          # The secret key of the seal, at least 32 characters. Leave it blank: the environment variable
          # MCIDENTITY_SKILLS_ITEM_KEY is used, and without it a random key is made once and saved here,
          # encrypted. Servers that share their settings then have the same key. Other servers between which
          # players take skill items need the same key: set it on each of them with
          # /mclibs settings secret MCIdentitySkills skill_items.key
          # A new key makes every older skill item unusable.
          key: ""
        """;

    private DefaultSettings() {
    }
}
