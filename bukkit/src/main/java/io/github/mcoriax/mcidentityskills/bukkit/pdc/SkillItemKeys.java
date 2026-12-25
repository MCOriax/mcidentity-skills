package io.github.mcoriax.mcidentityskills.bukkit.pdc;

import io.github.mcoriax.mcidentityskills.common.SkillKeys;
import org.bukkit.NamespacedKey;

/**
 * The namespaced persistent data container keys written onto a skill item.
 *
 * <p>Every {@link NamespacedKey} this plugin uses is built here, once, from the
 * names in {@link SkillKeys}. No listener, command, or codec constructs a key of
 * its own — a string literal key elsewhere in the code base is a bug.</p>
 *
 * <p>The namespace is what keeps the data ours: another plugin
 * writing {@code profession} onto an item cannot be mistaken for one of these,
 * and none of these can collide with a vanilla tag.</p>
 */
public final class SkillItemKeys {

    /**
     * Part of every skill item players own. Never derive it from the plugin name,
     * which has changed once already.
     */
    private static final String NAMESPACE = "mcidentityskill";

    private final NamespacedKey skillCode;
    private final NamespacedKey profession;
    private final NamespacedKey displayName;
    private final NamespacedKey skillSkin;
    private final NamespacedKey cooldownSeconds;
    private final NamespacedKey seal;

    /**
     * Creates the keys.
     */
    public SkillItemKeys() {
        this.skillCode = new NamespacedKey(NAMESPACE, SkillKeys.SKILL_CODE);
        this.profession = new NamespacedKey(NAMESPACE, SkillKeys.PROFESSION);
        this.displayName = new NamespacedKey(NAMESPACE, SkillKeys.DISPLAY_NAME);
        this.skillSkin = new NamespacedKey(NAMESPACE, SkillKeys.SKILL_SKIN);
        this.cooldownSeconds = new NamespacedKey(NAMESPACE, SkillKeys.COOLDOWN_SECONDS);
        this.seal = new NamespacedKey(NAMESPACE, SkillKeys.SEAL);
    }

    /**
     * @return The key holding the MythicMobs skill ID.
     */
    public NamespacedKey skillCode() {
        return skillCode;
    }

    /**
     * @return The key holding the profession allowed to use the item.
     */
    public NamespacedKey profession() {
        return profession;
    }

    /**
     * @return The key holding the human facing name.
     */
    public NamespacedKey displayName() {
        return displayName;
    }

    /**
     * @return The key holding the model ID rendered for the skill.
     */
    public NamespacedKey skillSkin() {
        return skillSkin;
    }

    /**
     * @return The key holding the local re-use guard in seconds.
     */
    public NamespacedKey cooldownSeconds() {
        return cooldownSeconds;
    }

    /**
     * @return The key holding the seal over the other values.
     */
    public NamespacedKey seal() {
        return seal;
    }
}
