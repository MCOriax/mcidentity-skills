---
name: 2026-08-27 Adopt the Shared Agent Instruction System
description: Adopting the shared instruction set, the connector bootstrap, the index tree, both wiki trees, and the seed memory.
tags:
  - agents/history
  - area/tasks
date: 2026-08-27
---

# 2026-08-27 Adopt the Shared Agent Instruction System

## 2026-08-27

### Goal and mode

Bring this repository onto the current LXAgents layout. A previous pass removed the
eleven instructions duplicated from the shared set but left the pre-connector *routing*
in place, so the repository read as adopted while still being structured as a standalone.

Mode **B — consumer**: the `lxagents-agents-base` connector is reachable and the remote is
`MCOriax/mcidentity-skill`, not the producer repository.

| # | Title | Scope | Repository | Branch | Files / areas | PR |
|---|---|---|---|---|---|---|
| 1 | Adopt the shared instruction system | Replace `INDEX.md` routing with `.agents/index/`, add the agent wiki and seed memory, rewrite the entry point. | mcidentity-skill | `docs/agents-setup` | `AGENTS.md`, `README.md`, `.agents/index/`, `.agents/wiki/`, `.agents/memory/`, `wiki/logs/0/3/1/` | |

One task, not four: the pieces are a single structural move that cannot be reviewed or
merged in parts — an index tree without the entry point that routes into it is not a
reviewable half.

### Decisions taken at intake

* **License stays the `# License` placeholder.** The user declined to pick one, which the
  procedure treats as a valid answer rather than a gap.
* **No version bump.** The restructure folds into `wiki/logs/0/3/1/CHANGELOG.md`, cut
  earlier in the same session and published nowhere, so amending it is not rewriting
  released history. `project-version` stays `0.3.1`.
* **`agents://` rather than `{shared}`.** The user asked for resource URIs everywhere. The
  connector rule's addressing table reserves `{shared}` for prose and `agents://` for
  resources; an explicit user instruction outranks it, and the substitution is
  unambiguous.
* **Four stale instructions left untouched.** `agents://rules/change-propagation.md` is
  explicit — documentation you fix yourself, an instruction you do not. They are reported
  as discovery findings instead.

### Task 1 — docs/agents-setup

Created the index tree at `.agents/index/`: `root-index` with the six-row router and an
empty override table, plus `agents-index`, `agent-wiki-index`, `project-wiki-index`,
`memory-index`, and `logs-index`. Deleted all four `INDEX.md` files — the root, `.agents/`,
`wiki/`, and `wiki/logs/` — which the directory mandate forbids at any depth.

No scope index sits below the split threshold: the largest folder in `.agents/` holds five
files, so `agents-index` lists every folder inline rather than delegating.

Added `.agents/wiki/context/repository-map.md`, the tree's first page, filled from real
discovery — the six Gradle modules and their import constraints, the four commands, the
generated paths, and the gotchas that actually bite (the `--offline` foojay failure, the
Java 25 toolchain, the literal assertions in `SkillGuiLayoutTest`).

Seeded `.agents/memory/state/repository-state.md`, corrected the existing task record's
`name` to `memory-tasks-system-code-constant`, and rewrote `AGENTS.md` as an activation
contract: connector bootstrap, the auto-activation contract naming all four mandatory
standard files, the trigger table mirrored row-for-row, reading order, routing protocol,
the iron rule, placement, the verbatim discovery-protocol block, the version rule, and the
no-session-links line. `README.md` now points at `project-wiki-index.md` and carries a
"Working with agents" note.

### Proposed but not created

Five discovery findings, all `local`, none applied: the storage contradiction in
`rules/repository.md`, and the four instructions still describing `INDEX.md` routing —
`docs/index-maintenance.md`, `planning/feature-implementation-steps.md`,
`skills/create-platform-implementation.md`, and `workflows/ci-pipeline.md`.
