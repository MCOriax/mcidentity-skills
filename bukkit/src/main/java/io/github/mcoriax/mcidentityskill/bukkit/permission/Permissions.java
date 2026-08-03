package io.github.mcoriax.mcidentityskill.bukkit.permission;

/**
 * Every permission node MCIdentitySkill declares, in one place.
 *
 * <p>The nodes are namespaced under {@code mcoriax.mcidentity.skill} so all of the
 * MCIdentity plugins sit under one prefix a server owner can grant or revoke as
 * a group. Each subcommand has its own node, an {@code .admin} parent grants
 * every administrative child at once, and {@code .*} grants everything.</p>
 *
 * <p>Exactly one node is player-facing: {@link #GUI}, which opens the menu with
 * a bare {@code /skill}. Equipping happens inside that menu, so a player needs
 * nothing else, and every subcommand is administrative and defaults to
 * operators only.</p>
 *
 * <p>Declared here rather than as string literals at each call site: a typo in a
 * literal fails open or closed silently, whereas a typo in a constant does not
 * compile.</p>
 */
public final class Permissions {

    /**
     * The prefix every node in this plugin shares.
     */
    public static final String ROOT = "mcoriax.mcidentity.skill";

    /**
     * Grants every administrative command in this plugin.
     */
    public static final String ADMIN = ROOT + ".admin";

    /**
     * Grants every command in this plugin, player and administrative alike.
     */
    public static final String ALL = ROOT + ".*";

    /**
     * Permission for the bare {@code /skill} menu. Granted to every player by
     * default: it is the whole player-facing surface of this plugin.
     */
    public static final String GUI = ROOT + ".command.gui";

    /**
     * Permission for {@code command.info}. Operators only by default.
     */
    public static final String INFO = ROOT + ".command.info";

    /**
     * Permission for {@code command.equip}. Operators only by default.
     *
     * <p>The administrative way into a slot. Players equip by clicking an empty
     * slot in the menu, which needs no node of its own.</p>
     */
    public static final String EQUIP = ROOT + ".command.equip";

    /**
     * Permission for {@code command.give}. Operators only by default.
     */
    public static final String GIVE = ROOT + ".command.give";

    /**
     * Permission for {@code command.clear}. Operators only by default.
     */
    public static final String CLEAR = ROOT + ".command.clear";

    private Permissions() {
    }
}
