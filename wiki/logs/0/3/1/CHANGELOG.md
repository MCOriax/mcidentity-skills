# Changelog — 0.3.1

**Released:** 2026-08-27

Clears a SonarQube maintainability finding in the MongoDB backend and makes the
`lxagents-agents-base` connector the single source for this repository's shared
conventions. No plugin behaviour changed in this release.

## Added

- `SYSTEM_CODE_FIELD` in `common/.../db/MongoDB.java`, naming the skill registry's
  `system_code` field once. The unique index, the upsert filter, the `setOnInsert`
  branch, and the read in `getSkills()` all resolve it through the constant, so a
  rename can no longer reach one site and miss another.
- `.agents/memory/` with `tasks/system-code-constant.md`, the task record for this
  release. The tree did not exist in this repository before now.
- The connector bootstrap block in `AGENTS.md`, stating how the shared instruction set
  is resolved and that this repository declares no overrides.
- Eleven repository-specific rows appended to the `AGENTS.md` trigger table, covering
  PDC storage, module isolation, Folia threading, profession restriction, MythicMobs,
  item data as untrusted input, dependencies, and jar publishing.

## Changed

- The `AGENTS.md` standing-conventions table is now the trigger table from
  `{shared}/rules/auto-activation.md`, mirrored row for row instead of the five local
  links it carried before.
- The reading order in `AGENTS.md` gains "resolve the shared instruction set" as step 2.
- `.agents/INDEX.md` records where the removed conventions are read from, and lists this
  repository's own instructions only.
- `.agents/rules/repository.md` and `wiki/logs/INDEX.md` reference the shared set rather
  than deleted local files.

## Removed

- Eleven instruction files duplicated from the shared set, each a stale copy shadowing a
  shared file by frontmatter `name`: `.agents/prompts/branch-and-commit.md`,
  `.agents/planning/task-workflow.md`, `.agents/git/branching-strategy.md`,
  `.agents/git/commit-conventions.md`, `.agents/git/pull-request-template.md`,
  `.agents/rules/directories.md`, `.agents/rules/versioning.md`, and all four of
  `.agents/creators/`. The `.agents/git/` and `.agents/creators/` directories are gone
  with them.

## Fixed

- SonarQube `java:S1192` on `MongoDB.java` — the `"system_code"` literal was written out
  four times.
