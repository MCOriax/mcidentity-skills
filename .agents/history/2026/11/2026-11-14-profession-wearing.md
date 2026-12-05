---
name: 2026-11-14 Profession Wearing
description: Task record for keying equipped skills by the player UUID and checking the worn profession, for MCIdentity 5.0.0 profession wearing; released as 0.9.0.
tags:
  - agents/history
  - area/tasks
date: 2026-11-14
---

# 2026-11-14 Profession Wearing

**Status:** done

*Opened on project version 0.8.1; closed on 0.9.0.*

## Goal

MCIdentity 5.0.0 drops identities: a player has one character, keyed by the player UUID,
and wears one profession at a time. MCIdentitySkill follows it. Skill access checks the
worn profession, and equipped skills belong to the player.

## Objective

* `DefaultSkillAccessPolicy` and `SkillEquipService` read only
  `IdentityProvider#getActiveProfession(UUID)` through `ProfessionSource`.
* `IdentitySource`, `ActiveIdentity` and the session cache bridge are removed;
  `ActiveProfession(playerUuid, professionCode)` replaces `ActiveIdentity`.
* `identity_equipped_skills` is keyed by `player_uuid` on SQLite, MySQL, PostgreSQL and
  MongoDB; the central routes keep their paths and carry the player UUID.
* `mcidentity-core-version` is 5.0.0.
* No migration and no legacy support: nothing is in production yet.

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| Migration | None (owner, 2026-11-14): the column is renamed in the create statement only. |
| Base profession | Still owns no skills: wearing `player` denies every skill item and the menu. |
| Version | `0.9.0`: the API and the storage key change. |

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Record the plan | `plan/profession-wearing` | #48 |
| 2 | Key skills by the player and check the worn profession | `refactor/profession-wearing` | #49 |
| 3 | Release 0.9.0 | `release/0.9.0` | #50 |

### Task 1 — plan/profession-wearing

Recorded the plan.

### Task 2 — refactor/profession-wearing

* `ActiveProfession(playerUuid, professionCode)` replaces `ActiveIdentity`; `IdentitySource`
  and `MCIdentityBridge` are gone, and `SkillEquipService` reads `ProfessionSource`.
* `identity_equipped_skills` keys by `player_uuid` on every backend; the central routes keep
  their paths and carry the player UUID.
* `NO_IDENTITY` and `NO_ACTIVE_IDENTITY` became `NO_PROFESSION` and `NO_ACTIVE_PROFESSION`.
* The enable check needs MCIdentity 5.0.0 (`ProfessionWearing` in the core bukkit module;
  the first try named `ActiveProfessionSession`, which the bukkit test classpath lacks).
* Wiki, knowledge pages and config comments reworded. Compiled locally with JDK 21; all 97
  tests pass.

### Task 3 — release/0.9.0

Set `project-version` to 0.9.0, added `wiki/logs/0/9/0/CHANGELOG.md`, and filled the PR
column.
