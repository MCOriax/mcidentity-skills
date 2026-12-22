---
name: Engine Jar Export
description: How the universal MCIdentitySkill jar is built, and what to check before shipping it.
tags:
  - agents/domain
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - platforms/engine/
updated: 2026-12-22
---

# Engine Jar Export

The `MCIdentitySkill` jar built by `platforms:engine` is the only artifact server owners
install. It carries the Folia scheduler and picks the right scheduler at enable time; the
shared scheduler types and the Bukkit scheduler come from the core plugin.

## Procedure

1. `./gradlew build`, or `./gradlew :platforms:engine:shadowJar` for the jar alone. The jar
   is `platforms/engine/build/libs/MCIdentitySkill-{version}.jar`.
2. The target server needs MCIdentity 5.0.0 or newer; MythicMobs is needed for casts
   ([[hard-dependencies]]).

## Checks before shipping

* The jar contains exactly one `plugin.yml`.
* No MythicMobs, Bukkit, Paper, Folia, MCIdentity or database driver classes are inside it.
* `depend` still names MCIdentity and `softdepend` still names MythicMobs.
