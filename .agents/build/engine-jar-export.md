---
name: Engine Jar Export
description: How the universal MCIdentitySkills jar is built, and what to check before shipping it.
tags:
  - agents/domain
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - platforms/engine/
updated: 2026-12-24
---

# Engine Jar Export

The `MCIdentitySkills` jar built by `platforms:engine` is the only artifact server owners
install. It runs on every supported platform; the scheduler comes from MCLibs.

## Procedure

1. `./gradlew build`, or `./gradlew :platforms:engine:shadowJar` for the jar alone. The jar
   is `platforms/engine/build/libs/MCIdentitySkills-{version}.jar`.
2. The target server needs MCLibs 0.4.0 and MCIdentity 7.0.0 or newer; MythicMobs is needed for casts
   ([[hard-dependencies]]).

## Checks before shipping

* The jar contains exactly one `plugin.yml`.
* No MythicMobs, Bukkit, Paper, Folia, MCLibs, MCIdentity or database driver classes are inside it.
* `depend` still names MCLibs and MCIdentity and `softdepend` still names MythicMobs.
