---
name: 2026-10-30 Plugin Refactor
description: Record of the command permission audit and the single-responsibility split of the oversized classes, closed by release 0.7.0.
tags:
  - agents/history
  - area/tasks
date: 2026-10-30
---

# 2026-10-30 Plugin Refactor

*Opened on project version 0.6.0.*

*Closed on version 0.7.0, cut with the owner's approval.*

**Status:** done — 3 of 3

## Goal

Every `/skill` subcommand is guarded by the permission node it declares, and the largest
multi-responsibility classes are split so each file has one job, with no change to
behaviour, config keys, the storage schema, messages, or the `api` module.

## Objective

* Every command and subcommand is audited: player-facing ones default to `true`, admin
  ones to `op`, every node checked in code is declared in all four `plugin.yml` files, and
  the `.admin` and `.*` parents list every child.
* Each subcommand handler checks its own node and stops when it is missing; tab
  completion and help hide what the sender lacks.
* The hot spots (`AbstractSqlSkillDB`, `AbstractMCIdentitySkillPlugin`,
  `MCIdentitySkillCommand`, `SkillEquipService`, `MongoDB`, `MCIdentitySkillService`) are
  split into single-responsibility classes; `./gradlew build` passes.
* The chain merges in order and Publish/Release are green for 0.7.0.

## Detail and constraints

* The owner approved the plan, the pull requests, the merges and version `0.7.0` ahead
  of time, and asked for the recommended option on every question.
* The `lxagents-agents-base` connector was not available in this session; the local set
  and the organisation's instruction files were followed.
* MCIdentity 4.11.0 is released; this add-on keeps compiling against 4.7.0, because it
  needs no newer API.

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Command permissions | `refactor/command-permissions` | #36 |
| 2 | Single-responsibility split | `refactor/single-responsibility` | #37 |
| 3 | Release | `release/0.7.0` | #38 |

## Entries

### Task 1 — refactor/command-permissions

* Audit: `/skill` → `command.gui` (true); `info`, `equip`, `give`, `clear` →
  `command.{name}` (op). All five nodes plus `.admin` and `.*` were already declared
  identically in the four `plugin.yml` files; no legacy node exists.
* Bug: the dispatch helper returned `true` after refusing, so `require(...) && handle(...)`
  ran every handler anyway — `/skill`, `info` and `equip` were reachable without their
  nodes. `give` and `clear` also demanded the `.admin` parent, so their own nodes could not
  be granted alone. Now `denied(...) || handle(...)` stops the handler and each subcommand
  checks only its own node.
* Tab completion and `SendHelp` offer each subcommand only to a holder of its node, instead
  of everything to `.admin` holders and nothing to anyone else; the menu click re-checks
  `command.gui`.
* `MCIdentitySkillCommandTest` and `MCIdentitySkillTabCompleterTest` added;
  `wiki/reference/commands.md` and `wiki/guides/testing.md` updated.
* Next: task 2 splits the oversized classes.

### Task 2 — refactor/single-responsibility

* `common.db`: `DatabaseTasks` owns the worker pool and the schema/write/read failure
  rules both `AbstractSqlSkillDB` and `MongoDB` carried; `StoredSkillType` replaces the
  two anonymous `SkillType` classes.
* `MCIdentitySkillCommand` became a router over `commands.subcommands`
  (`MenuSubcommand`, `InfoSubcommand`, `EquipSubcommand`, `GiveSubcommand`,
  `ClearSubcommand`, behind `SkillSubcommand`); `util.EquipResultMessages` and
  `OpenSkillGui.open` replace the copies the command and `SkillGuiListener` shared.
* `EquippedSkillCodes` takes the skill-code comparison out of `SkillEquipService`;
  `MCIdentitySkillService` fires its two events through one helper.
* `HardDependencies` and `config.StorageSettingsReader` take the dependency checks and
  the `database` block out of `AbstractMCIdentitySkillPlugin`.
* No public `api` type, config key, schema or message changed; `./gradlew build` green.
  Repository map and `wiki/reference/equipped-skill-storage.md` updated.
* Next: the release task.

### Task 3 — release/0.7.0

Cut version 0.7.0 with the owner's approval: `project-version` bumped, and
`wiki/logs/0/7/0/CHANGELOG.md` covers #36 and #37, with its row in the logs index (the
missing 0.6.0 row was added alongside). The `PR` column above is filled and the record is
closed. Publish tags `v0.7.0` when this branch's pull request merges.
