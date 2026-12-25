package io.github.mcoriax.mcidentityskills.common;

import io.github.mcoriax.mcidentityskills.api.model.SkillData;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Proves that this plugin made a skill item. A creative client can write any item
 * data, but it cannot make the HMAC-SHA-256 seal without the key of the server.
 */
public final class SkillItemSeal {

    private static final String ALGORITHM = "HmacSHA256";

    private final SecretKeySpec key;

    /**
     * @param key The secret key, from {@link SkillItemKeySource}.
     */
    public SkillItemSeal(String key) {
        this.key = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), ALGORITHM);
    }

    /**
     * @param skill What the item defines.
     * @return The seal to store on the item.
     */
    public String of(SkillData skill) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(key);
            return Base64.getEncoder().encodeToString(mac.doFinal(bytes(skill)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not seal a skill item", e);
        }
    }

    /**
     * @param skill What the item claims.
     * @param seal  The seal on the item; null when it has none.
     * @return True when the seal was made for exactly these values.
     */
    public boolean matches(SkillData skill, String seal) {
        return seal != null && MessageDigest.isEqual(
                of(skill).getBytes(StandardCharsets.UTF_8), seal.getBytes(StandardCharsets.UTF_8));
    }

    /** Every value with its length, so moving a character between two values changes the seal. */
    private static byte[] bytes(SkillData skill) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeUTF(skill.skillCode());
            out.writeUTF(ProfessionMatcher.normalize(skill.profession()));
            out.writeUTF(skill.displayName() == null ? "" : skill.displayName());
            out.writeUTF(skill.skillSkin() == null ? "" : skill.skillSkin());
            out.writeInt(skill.cooldownSeconds());
        } catch (IOException e) {
            throw new IllegalStateException("Could not write to memory", e);
        }
        return bytes.toByteArray();
    }
}
