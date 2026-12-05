---
name: 2026-11-13 MythicMobs as a Soft Dependency
description: Task record for letting MCIdentitySkill enable without MythicMobs, so the server loads it and writes its data folder; released as 0.8.1.
tags:
  - agents/history
  - area/tasks
date: 2026-11-13
---

# 2026-11-13 MythicMobs as a Soft Dependency

**Status:** done

*Opened on project version 0.8.0; closed on 0.8.1.*

## Goal

MCIdentitySkill loads on a server that has no MythicMobs and writes
`plugins/MCIdentitySkill/config.yml` like the other MCIdentity add-ons do.

## Finding

On the owner's PaperMC server `/plugins` listed MCIdentitySkill in red and
`plugins/` had no `MCIdentitySkill` folder. The server has no MythicMobs, and
every `plugin.yml` listed MythicMobs under `depend:`, so the server refused to
load the plugin at all. `onEnable` never ran and `saveDefaultConfig()` was never
reached. MCIdentity 4.12.0 still exports `PlatformScheduler`, so the core check
was not the cause.

## Objective

* MythicMobs moves from `depend:` to `softdepend:` in the engine, spigotmc,
  papermc and foliamc `plugin.yml`.
* `HardDependencies.verify` fails only on a missing MCIdentity; a missing
  MythicMobs is a warning.
* `MythicSkillCaster` touches no MythicMobs class while MythicMobs is not
  enabled: every cast is refused, every lookup answers unknown, and the reason
  is logged once.
* The docs that called MythicMobs a hard dependency say it is optional.
* `./gradlew build` passes.

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Record the plan | `plan/mythicmobs-softdepend` | #45 |
| 2 | Make MythicMobs optional | `fix/mythicmobs-softdepend` | #46 |
| 3 | Release 0.8.1 | `release/0.8.1` | #47 |

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| Keep MythicMobs required, or make it optional? | Optional. A skill still never casts without it, so nothing is let through; the plugin just loads and writes its config. Asked on a decision card, recommended option taken. |
| Version | `0.8.1`: a fix, no API change. |

### Task 1 — plan/mythicmobs-softdepend

Recorded the finding and the plan.

### Task 2 — fix/mythicmobs-softdepend

* MythicMobs moved from `depend:` to `softdepend:` in all four `plugin.yml`.
* `HardDependencies.verify` warns on a missing MythicMobs and fails only on a
  missing MCIdentity; `mythicMobsEnabled` is the one presence check.
* `MythicSkillCaster` takes a `BooleanSupplier` and refuses every cast and
  lookup while MythicMobs is not enabled, logging the reason once.
  `MythicSkillCasterTest` covers it.
* The human wiki (`mythicmobs.md`, `installation.md`, `architecture.md`) and
  the agent files `knowledge/mythicmobs-integration.md` and
  `dependencies/hard-dependencies.md` now say MythicMobs is optional.
* `./gradlew build` passes, 17 test classes, no failures. A live Paper start
  was not run here.

### Task 3 — release/0.8.1

Set `project-version` to 0.8.1, added `wiki/logs/0/8/1/CHANGELOG.md`, and filled the PR
column.
