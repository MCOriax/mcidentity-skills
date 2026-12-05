---
name: Storage Backends
description: The MCIdentitySkill database backends behind IMCIdentitySkillDB, how one is selected, and how they fail.
tags:
  - agents/domain
  - area/storage
related:
  - "[[pdc-storage]]"
source-paths:
  - api/
  - common/
updated: 2026-12-05
---

# Storage Backends

All persistence goes through `api/db/IMCIdentitySkillDB`, created by
`MCIdentitySkillStorageManager` and reached through `MCIdentitySkillStorageProvider` in
`common`.
`database.type` in `config.yml` selects one, read by `bukkit/config/StorageSettingsReader`:

| Type | Class |
|---|---|
| `sqlite` (default) | `common/db/SQLiteDB` |
| `mysql` | `common/db/MySQLDB` |
| `postgresql` | `common/db/PostgreSQLDB` |
| `mongodb` | `common/db/MongoDB` (collections of the same names) |
| `central` | `common/central/MCIdentitySkillCentralServer`, over the core's `CentralHttpClient` |

## Rules

* The SQL backends share query logic in `AbstractSqlSkillDB`; each supplies its connection
  and DDL. All backends run on the `DatabaseTasks` worker pool.
* Every method returns a `CompletableFuture`. Reads log and resolve to a fallback ("nothing
  equipped"), writes log and complete normally, and schema initialization completes
  exceptionally so startup reports it.
* Bind every value; never format a caller's string into SQL.
* A contract or schema change lands in every backend, including the central client, in the
  same change. Drivers are `compileOnly` and listed under `libraries` in `plugin.yml`.
