# Changelog — 0.3.1

**Released:** 2026-08-27

Clears a SonarQube maintainability finding in the MongoDB backend, makes the
`lxagents-agents-base` connector the single source for this repository's shared
conventions, and moves the repository onto the current LXAgents layout. No plugin
behaviour changed in this release.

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
- `.agents/index/` — the centralized index tree replacing the `INDEX.md` routing:
  `root-index.md` (router plus the override table), `agents-index.md`,
  `agent-wiki-index.md`, `project-wiki-index.md`, `memory-index.md`, and `logs-index.md`.
- `.agents/wiki/` — the agent knowledge tree, opening with
  `context/repository-map.md`: module layout and import constraints, build and test
  commands, entry points, generated paths, and the gotchas that bite.
- `.agents/memory/state/repository-state.md` and `.agents/memory/tasks/agents-setup.md`,
  the seed memory a consuming repository is required to carry.
- An "Instruction set mode" section in `.agents/rules/repository.md`, naming Mode B and
  the connector it resolves.
- A "Working with agents" section in `README.md`.

## Changed

- `AGENTS.md` rewritten as an activation contract: the connector bootstrap block, the
  auto-activation contract naming all four mandatory standard files, the trigger table
  from `agents://rules/auto-activation.md` mirrored row for row, the reading order, the
  routing protocol, the iron rule, the placement mandate, the verbatim discovery-protocol
  block, the version rule, and the no-session-links line.
- Shared files are referenced by `agents://` resource URI throughout, rather than by the
  `{shared}` prose placeholder.
- `README.md` points at `.agents/index/project-wiki-index.md` as the documentation map.
- The task record's frontmatter `name` corrected to `memory-tasks-system-code-constant`,
  matching the `memory-{type}-{topic}` convention.

## Removed

- Eleven instruction files duplicated from the shared set, each a stale copy shadowing a
  shared file by frontmatter `name`: `.agents/prompts/branch-and-commit.md`,
  `.agents/planning/task-workflow.md`, `.agents/git/branching-strategy.md`,
  `.agents/git/commit-conventions.md`, `.agents/git/pull-request-template.md`,
  `.agents/rules/directories.md`, `.agents/rules/versioning.md`, and all four of
  `.agents/creators/`. The `.agents/git/` and `.agents/creators/` directories are gone
  with them.
- All four `INDEX.md` files — the repository root, `.agents/`, `wiki/`, and `wiki/logs/`.
  The directory mandate permits no file of that name at any depth; their routing now lives
  in `.agents/index/`.

## Fixed

- SonarQube `java:S1192` on `MongoDB.java` — the `"system_code"` literal was written out
  four times.
