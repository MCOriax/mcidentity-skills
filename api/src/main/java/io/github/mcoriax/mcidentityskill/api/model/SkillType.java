package io.github.mcoriax.mcidentityskill.api.model;

/**
 * A skill type registered on the server.
 *
 * <p>Mirrors {@code Rune} in MCIdentityRune: registering a type does not give it
 * to anybody, it only declares that the type exists so it can be handed out,
 * inspected, or browsed later.</p>
 *
 * <p>Distinct from {@link SkillData}, which is what an individual skill item
 * carries in its persistent data container. A type is the server-side catalogue
 * entry; the item is the thing a player holds.</p>
 */
public interface SkillType {

    /**
     * Gets the unique system code.
     *
     * @return The system code, always lower-cased.
     */
    String getSystemCode();

    /**
     * Gets the display name.
     *
     * @return The display name.
     */
    String getDisplayName();

    /**
     * Gets the item template for this skill type, serialised to Base64.
     *
     * <p>Optional, and separate from the equipped slots: a template declares
     * what the skill <em>looks like</em>, whereas
     * {@code identity_equipped_skills} records what an identity actually wears.</p>
     *
     * @return The Base64 item, or null when the type has no item template.
     */
    String getItem();
}
