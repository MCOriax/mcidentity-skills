---
name: 2026-12-22 Optimize Plugin
description: Task record for building MCIdentitySkill from one platform module, moving its shared code to MCLibs and MCIdentity 6.0.0, removing dead code and fixing the equip bugs; closes with release 0.10.0.
tags:
  - agents/history
  - area/architecture
date: 2026-12-22
---

# Optimize Plugin

**Status:** in progress

## Goal

Less code to maintain with the same behaviour: the build comes from the convention plugin, one platform module is left, shared code comes from the MCLibs and MCIdentity plugins, and each class has one responsibility.

## Tasks

| # | Title | Branch | Scope |
|---|---|---|---|
| 1 | Build with the convention plugin only | `build/convention-plugin` | Gradle files, one `platforms/engine` module with the only resources |
| 2 | Use MCLibs and MCIdentity 6.0.0 | `refactor/single-responsibility` | Scheduler, AI tools, storage worker, central client, profession lookup; one plugin class; the unused skill type registry |
| 3 | Fix equipping | `fix/skill-equip` | Two equips at once, items lost or duplicated around a storage write |
| 4 | Release 0.10.0 | `release/0.10.0` | Version, changelog, human docs, closing this record |

## Progress

### Task 1: build/convention-plugin

- `io.github.mcengine.build-logic` 0.3.0 comes from the Gradle Plugin Portal and supplies the dependencies, `plugin.yml` expansion and the shaded jar that each module configured before.
- `platforms/spigotmc`, `platforms/papermc` and `platforms/foliamc` are gone. Only the engine jar was ever shipped, and their copies of the resources were identical. The Folia scheduler moved to `platforms/engine`, and `PluginDescriptorTest` to `bukkit`, where it reads the one descriptor.
- `exportJar` and `ENGINE_PLUGIN_JAR_PATH` are gone; the GitHub release ships the jar.
- `./gradlew build` passes, and the engine jar holds the same resources and classes as before apart from the removed entry points.
