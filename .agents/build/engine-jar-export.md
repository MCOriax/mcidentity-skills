---
name: Engine Jar Export
description: How the universal MCIdentitySkill jar is built and copied to a test server, and what to check before shipping it.
tags:
  - agents/domain
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - platforms/engine/
updated: 2026-12-05
---

# Engine Jar Export

The `MCIdentitySkill` jar built by `platforms:engine` is the only artifact server owners
install. It carries the Folia scheduler and picks the right scheduler at enable time; the
shared scheduler types and the Bukkit scheduler come from the core plugin.

## Procedure

1. `./gradlew build`. The engine's `shadowJar` runs as part of `build`; `exportJar` copies
   the jar into the root `build/` directory.
2. When `ENGINE_PLUGIN_JAR_PATH` points at a plugins folder, `exportJar` also copies it
   there, deleting older jars of this project first.
3. The target server needs MCIdentity 5.0.0 or newer; MythicMobs is needed for casts
   ([[hard-dependencies]]).

## Checks before shipping

* The jar contains exactly one `plugin.yml`, the engine's.
* No MythicMobs, Bukkit, Paper, Folia, MCIdentity or database driver classes are inside it.
* `depend` still names MCIdentity and `softdepend` still names MythicMobs.
