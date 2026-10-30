package io.github.mcoriax.mcidentityskill.common.db;

import io.github.mcoriax.mcidentityskill.api.model.SkillType;

/**
 * One row of the skill type registry, as every backend reads it back.
 *
 * @param systemCode  The skill's system code.
 * @param displayName The skill's display name.
 * @param item        The serialised item.
 */
record StoredSkillType(String systemCode, String displayName, String item) implements SkillType {

    /** {@inheritDoc} */
    @Override
    public String getSystemCode() {
        return systemCode;
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return displayName;
    }

    /** {@inheritDoc} */
    @Override
    public String getItem() {
        return item;
    }
}
