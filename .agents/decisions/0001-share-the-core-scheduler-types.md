---
name: 0001 Share the Core Scheduler Types
description: MCIdentitySkill uses the core plugin's PlatformScheduler types and keeps its own Schedulers registry.
tags:
  - agents/decision
  - area/threading
date: 2026-10-11
status: superseded
related:
  - "[[folia-threading-model]]"
  - "[[mcidentity-integration]]"
  - "[[0006-shared-code-from-mclibs]]"
---

# 0001 Share the Core Scheduler Types

> [!note] Superseded by [[0006-shared-code-from-mclibs]]

## Context

The rune, skill and cosmetic add-ons each carried a copy of the scheduler abstraction.

## Decision

`PlatformScheduler`, `PlatformTask` and `BukkitPlatformScheduler` come from the core `mcidentity-bukkit` artifact (`compileOnly`, non-transitive, version in `mcidentity-core-version` in `gradle.properties`). The `Schedulers` registry is not shared: this plugin keeps its own, bound to its own `Plugin` instance, so tasks are cancelled with the plugin that scheduled them. `SharedSchedulerTest` fails if a source imports the core's `Schedulers`.

## Consequences

- `EngineSchedulers` builds the scheduler in a package-private factory so the engine plugin class links without the core types. On an older core the plugin disables itself with a clear message instead of failing with `NoClassDefFoundError`.
- The Folia scheduler class stays per add-on in `platforms:engine`.
- Do not add core types to a signature of the engine plugin class.

## Evidence

- `bukkit/src/main/java/io/github/mcoriax/mcidentityskills/bukkit/scheduler/Schedulers.java`
- `platforms/engine/` (`EngineSchedulers`)
- [[folia-threading-model]]
