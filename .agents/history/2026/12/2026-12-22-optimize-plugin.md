---
name: 2026-12-22 Optimize Plugin
description: Task record for building MCIdentitySkill from one platform module, moving its shared code to MCLibs and MCIdentity 6.0.0, removing dead code and fixing the equip bugs; closes with release 0.10.0.
tags:
  - agents/history
  - area/architecture
date: 2026-12-22
---

# Optimize Plugin

**Status:** done

## Goal

Less code to maintain with the same behaviour: the build comes from the convention plugin, one platform module is left, shared code comes from the MCLibs and MCIdentity plugins, and each class has one responsibility.

## Tasks

| # | Title | Branch | Scope |
|---|---|---|---|
| 1 | Build with the convention plugin only | `build/convention-plugin` | Gradle files, one `platforms/engine` module with the only resources |
| 2 | Use MCLibs and MCIdentity 6.0.0 | `refactor/single-responsibility` | Scheduler, AI tools, storage worker, central client, profession lookup; one plugin class; the unused skill type registry |
| 3 | Rename the plugin to MCIdentitySkills | `refactor/plugin-name` | Plugin, jar, data folder and main class; fixed namespace for the item keys |
| 4 | Fix equipping | `fix/skill-equip` | Two equips at once, items lost or duplicated around a storage write |
| 5 | Release 0.10.0 | `release/0.10.0` | Version, changelog, human docs, closing this record |

## Progress

### Task 1: build/convention-plugin

- `io.github.mcengine.build-logic` 0.3.0 comes from the Gradle Plugin Portal and supplies the dependencies, `plugin.yml` expansion and the shaded jar that each module configured before.
- `platforms/spigotmc`, `platforms/papermc` and `platforms/foliamc` are gone. Only the engine jar was ever shipped, and their copies of the resources were identical. The Folia scheduler moved to `platforms/engine`, and `PluginDescriptorTest` to `bukkit`, where it reads the one descriptor.
- `exportJar` and `ENGINE_PLUGIN_JAR_PATH` are gone; the GitHub release ships the jar.
- `./gradlew build` passes, and the engine jar holds the same resources and classes as before apart from the removed entry points.

### Task 2: refactor/single-responsibility

- The scheduler, chat messages, agent settings and AI tool registration come from MCLibs; the storage worker, settings reader, schema retry, central client and profession lookup come from MCIdentity 6.0.0 ([[0006-shared-code-from-mclibs]]).
- One plugin class, `MCIdentitySkillPlugin`, replaces the abstract class and the engine subclass. `platforms/engine` holds resources only. Services receive the scheduler and storage they use; the static registries are gone.
- The skill type registry (`createSkill`, `getSkills`, `SkillType`) had no caller and is gone. Its table stays in existing databases.
- Changed on the way: PostgreSQL reads its own `database.postgresql` settings, where it read the MySQL ones before; an unknown `database.type` disables the plugin, where it fell back to SQLite; a failed schema step is tried again; shutdown waits for queued writes.

### Task 3: refactor/plugin-name

- The plugin, its jar and its data folder are named `MCIdentitySkills`, and the plugin class `MCIdentitySkillsPlugin`. The owner asked for the plugin name only, so the repository, artifact, package, command, permission and storage names stay.
- The item keys have the fixed namespace `mcidentityskill` ([[0007-fix-the-item-key-namespace]]). With the namespace taken from the plugin, `SkillItemCodecTest` failed under the new name.

### Task 4: fix/skill-equip

- Two equips at once filled two slots with one skill, or replaced a filled slot. One equip per player runs at a time and the insert skips a filled slot.
- The item was taken from the hand after the write, so a player could keep or duplicate it, and a failed write still consumed it. It now leaves the hand first and comes back when it was not stored.
- A failed read looked like empty slots. Failures now reach the menu, the equip and the AI tools.
- `SkillEquipService` did not compare the profession of the item, although the rules say so.
- `/skill give` told the target, not the sender, about problems, lost an item that did not fit, and touched the target's inventory off its thread on Folia.
- `IMCIdentitySkillDB#setEquippedSkill` became `equipSkill`, which answers whether the slot was free.
- The tests for two equips at once, the profession, hidden storage failures and the `/skill give` answers failed on the behaviour before this branch. No server, MongoDB, MySQL or PostgreSQL was available, so those paths are compiled only.

### Task 5: release/0.10.0

- `project-version` is 0.10.0, with `wiki/logs/0/10/0/CHANGELOG.md`. The wiki pages that said the plugin has no storage now describe the equipped-skill storage.
- `./gradlew build` passes. Not run on a live server.
