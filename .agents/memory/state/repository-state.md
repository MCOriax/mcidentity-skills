---
name: memory-state-repository-state
description: Current known state of the MCIdentitySkill repository — what exists, what does not, and the next obvious step.
---

# Repository State

## 2026-08-27

**Stack.** Gradle multi-project Java 25 plugin: `api`, `common`, `bukkit`, and
`platforms:{spigotmc,papermc,foliamc,engine}`. Version `0.7.0` in `gradle.properties`.
Default branch `master`. `./gradlew build` passes — 31 tasks, all tests green — and
exports `MCIdentitySkill-{version}.jar`.

**Release.** 0.7.0 cut on `release/0.7.0` (2026-10-30), stacked on
`refactor/single-responsibility` and `refactor/command-permissions`; Publish tags `v0.7.0`
when its pull request merges. `v0.6.0` is the previous tag.

**Permissions.** Each `/skill` subcommand checks its own node through
`MCIdentitySkillCommand`'s router; completion and help hide what the sender lacks.

**Instruction system.** Mode B consumer. The shared set resolves through the
`lxagents-agents-base` connector and nothing shared is copied here. Routing is the
`.agents/index/` tree; the override table is empty and that is deliberate. Both wiki trees
exist: `wiki/` for humans, `.agents/wiki/` for agents.

**Recently landed.** The `system_code` constant fix in `MongoDB.java` (issue #14, merged
through pull requests #15–#18), and the removal of eleven instructions duplicated from the
shared set. A duplicate audit run after that merge examined 31 candidates and found zero
duplicates.

**Known contradiction, not yet resolved.** `.agents/rules/repository.md` carries both
"Equipped skills are stored" and "No storage… never add a database", while `common/…/db/`
ships MongoDB, MySQL, and SQLite backends. The narrow reading is correct — slot
assignments persist, definitions stay on the item — but the file states both. Raised as a
discovery finding; the user has not selected it.

**Left stale on purpose.** Four local instructions still reference the removed `INDEX.md`
routing: `docs/index-maintenance.md` (whose whole subject it is),
`planning/feature-implementation-steps.md`, `skills/create-platform-implementation.md`,
and `workflows/ci-pipeline.md`. An agent does not rewrite an instruction on its own —
`agents://rules/change-propagation.md`. All four are open discovery findings.

**Next obvious step.** Settle those five findings with the user, starting with
`index-maintenance.md`, which now describes a routing model the repository no longer uses.
