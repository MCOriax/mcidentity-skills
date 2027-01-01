---
name: MCIdentity Integration
description: What MCIdentitySkills reads from MCIdentityProfessions, how the lookup is bound, and the core artifacts it compiles against.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[hard-dependencies]]"
source-paths:
  - bukkit/
  - common/
  - gradle.properties
updated: 2027-01-01
---

# MCIdentity Integration

MCIdentity is the core plugin and MCIdentityProfessions owns professions; both are hard
dependencies. This add-on reads one thing from MCIdentityProfessions at runtime: the profession the player
currently wears.

## The lookup

* `api/ProfessionSource` is the pure-Java contract; `api` and `common` never name an
  MCIdentity type.
* `MCIdentitySkillsLifecycle` loads `MCIdentityProfessionsProvider` from the services manager and binds it to
  `getActiveProfession(UUID)`, a
  synchronous RAM-only lookup that returns empty when the player has no active session,
  which denies.
* Never read or write MCIdentity's database, config or item formats.

## Keyed by the player

A player has one character, keyed by their own UUID, wearing one
profession at a time. Equipped slots are keyed by the player UUID
(`ActiveProfession.playerUuid()`); the worn profession is read once when an action starts.

## Compile-time artifacts

`common` compiles against `io.github.mcoriax:mcidentity-common` (`DatabaseWorker` for the
database backends, `CentralStorageClient` for the central one) and `bukkit` against
`io.github.mcoriax:mcidentity-professions-bukkit`, which brings `mcidentity-bukkit` (`DatabaseOptions`, `StorageRetry`). Both are
`compileOnly` and never shaded; the versions are in the module build files. The version
floor is in [[hard-dependencies]].
