---
name: Server Jar Export
description: How the universal MCIdentitySkills jar is built, and what to check before shipping it.
tags:
  - agents/domain
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - bukkit/
updated: 2026-12-26
---

# Server Jar Export

The `MCIdentitySkills` jar built by `bukkit` is the only artifact server owners
install. It runs on every supported platform; the scheduler comes from MCLibs.

## Procedure

1. `./gradlew build`, or `./gradlew :bukkit:shadowJar` for the jar alone. The jar
   is `build/libs/MCIdentitySkills-{version}.jar`.
2. The target server needs MCLibs 0.14.0 and MCIdentity 9.0.0 and MCIdentityProfessions 0.1.0 or newer; MythicMobs is needed for casts
   ([[hard-dependencies]]).

## Checks before shipping

* The jar contains exactly one `plugin.yml`.
* No MythicMobs, Bukkit, Paper, Folia, MCLibs, MCIdentity or database driver classes are inside it.
* `depend` still names MCLibs, MCIdentity and MCIdentityProfessions and `softdepend` still names MythicMobs.
