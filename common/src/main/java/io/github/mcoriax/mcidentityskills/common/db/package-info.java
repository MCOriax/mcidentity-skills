/**
 * Storage backends for equipped skills.
 *
 * <p>The three SQL dialects share every query through {@link
 * io.github.mcoriax.mcidentityskills.common.db.AbstractSqlSkillDB} and differ
 * only in their driver, item column type and upsert syntax, so a bug in the shared logic
 * shows up in all of them at once and is fixed in one place.</p>
 */
package io.github.mcoriax.mcidentityskills.common.db;
