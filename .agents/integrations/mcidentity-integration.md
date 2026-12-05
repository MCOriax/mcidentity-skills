---
name: MCIdentity Integration
description: What MCIdentitySkill reads from the core MCIdentity plugin, how the lookup is bound, and the core artifacts it compiles against.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[hard-dependencies]]"
source-paths:
  - bukkit/
  - common/
  - gradle.properties
updated: 2026-12-05
---

# MCIdentity Integration

MCIdentity is the core plugin and a hard dependency. It owns professions, stats and
sessions. This add-on reads one thing from it at runtime: the profession the player
currently wears.

## The lookup

* `api/ProfessionSource` is the pure-Java contract; `api` and `common` never name an
  MCIdentity type.
* `bukkit/identity/MCIdentityProfessionSource` binds it to the core's
  `IdentityProvider#getActiveProfession(UUID)`, a synchronous RAM-only lookup, resolved
  reflectively through the MCIdentity plugin's classloader once at enable time. It returns
  empty when the player has no active session.
* Any resolution failure means "no active profession", which denies, never allows.
* Never read or write MCIdentity's database, config or item formats.

## Keyed by the player

Since MCIdentity 5.0.0 a player has one character, keyed by their own UUID, wearing one
profession at a time. Equipped slots are keyed by the player UUID
(`ActiveProfession.playerUuid()`); the worn profession is read once when an action starts.

## Compile-time artifacts

`common` compiles against `io.github.mcoriax:mcidentity-common` (`CentralHttpClient` for
the central backend) and `bukkit` and the platform modules against
`io.github.mcoriax:mcidentity-bukkit` (the scheduler types). Both are `compileOnly`,
`transitive = false`, never shaded, at `mcidentity-core-version` in `gradle.properties`.
The version floor is in [[hard-dependencies]].
