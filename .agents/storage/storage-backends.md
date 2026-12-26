---
name: Storage Backends
description: The MCIdentitySkills database backends behind IMCIdentitySkillDB, how one is selected, and how they fail.
tags:
  - agents/domain
  - area/storage
related:
  - "[[pdc-storage]]"
source-paths:
  - api/
  - common/
updated: 2026-12-26
---

# Storage Backends

All persistence goes through `api/db/IMCIdentitySkillDB`, created by `SkillStorageFactory`
in `common`. `database.type` in `settings.yml` selects one; MCIdentity's `DatabaseOptions`
reads the settings block of that type:

| Type | Class |
|---|---|
| `sqlite` (default) | `common/db/SQLiteDB` |
| `mysql` | `common/db/MySQLDB` |
| `postgresql` | `common/db/PostgreSQLDB` |
| `mongodb` | `common/db/MongoDB` (a collection of the same name) |
| `central` | `common/central/MCIdentitySkillCentralServer`, over the core's `CentralStorageClient` |

## Rules

* The SQL backends share every query in `AbstractSqlSkillDB`; each supplies its driver, URL,
  item column type and insert. All backends run on MCIdentity's `DatabaseWorker`, whose
  shutdown waits for queued writes.
* Every method returns a `CompletableFuture`, which fails when the backend failed
  ([[safe-degradation]]). `StorageRetry` logs a failed schema step and tries again.
* `equipSkill` stores only into a free slot and only a skill in no other slot, and answers which
  rule refused it: an insert that skips key conflicts in SQL (unique `(player_uuid, skill_code)`),
  an upsert that conflicts on `_id` in MongoDB (`skill_codes` holds the codes), and `expect_empty`
  with `skill_code` on the central route (409 `slot_taken` or `already_equipped`).
* JDBC addresses come from `MCLibsProvider.mysqlUrl` and `postgresqlUrl` with the `ssl` setting.
* Bind every value; never format a caller's string into SQL.
* A contract or schema change lands in every backend, including the central client, in the
  same change. Drivers are `compileOnly`, and MCLibs provides them. A new one goes into the `plugin.yml` of
  MCLibs first.
