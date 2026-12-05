---
name: 2026-11-14 Soft Depend on MCMultiverse and MCRealm
description: Task record for listing MCMultiverse and MCRealm under softdepend in every MCIdentitySkill plugin.yml, so they enable first when installed; closes with release 0.9.1.
tags:
  - agents/history
  - area/tasks
date: 2026-11-14
---

# 2026-11-14 Soft Depend on MCMultiverse and MCRealm

**Status:** done, merged through release 0.9.1

*Opened on project version 0.9.0; closed on 0.9.1.*

## Goal

MCMultiverse and MCRealm create the shared `accounts` table that every MCPlugins plugin
keyed by `account_type` + `account_uuid` points its foreign keys at. Every plugin in the
family lists both under `softdepend`, so when either is installed it enables first and
the load order is the same across the family. Neither is required.

## Objective

* Every platform `plugin.yml` (engine, spigotmc, papermc, foliamc) lists `MCMultiverse`
  and `MCRealm` under `softdepend`, keeping the existing entries. The hard `depend` on MCIdentity stays, with its version floor unchanged; `MythicMobs` and `MCAgents` stay.
* No code calls either plugin, so the build gains no dependency on their jars.
* MCIdentitySkill stores nothing keyed by `account_type` + `account_uuid`, so it does not create
  the shared `accounts` table.
* `./gradlew build` passes; Publish and Release are green on 0.9.1.

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| Adopt the shared `accounts` table | No. Checked every table and collection: none is keyed by `account_type` + `account_uuid`. |
| Version | `0.9.1`: a load-order hint only; nothing changes for an installed server. |

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Record the plan | `plan/softdepend-universe` | #52 |
| 2 | Soft depend on MCMultiverse and MCRealm | `chore/softdepend-universe` | #53 |
| 3 | Release 0.9.1 | `release/0.9.1` | #54 |

## Progress

### Task 1 — plan/softdepend-universe

Record opened. Nothing built yet.

### Task 2 — chore/softdepend-universe

* All four platform `plugin.yml` list `MCMultiverse` and `MCRealm` under `softdepend`,
  keeping every existing entry.
* No table or collection is keyed by `account_type` + `account_uuid`, so the shared
  `accounts` table is not adopted.
* `./gradlew build` passes locally.

### Task 3 — release/0.9.1

* Set `project-version=0.9.1` and added `wiki/logs/0/9/1/CHANGELOG.md`.
* The chain merges in order #52 to #54; merging #54 runs Publish, then Release.
