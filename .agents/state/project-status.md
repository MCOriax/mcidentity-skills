---
name: Project Status
description: Current state of the mcidentity-skills repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2027-01-02
---

# Project Status

> [!abstract] Snapshot
> `mcidentity-skills` is at version 0.22.0. It builds the MCIdentitySkills plugin. It adds profession-restricted skill items that cast MythicMobs skills, and ten permanent equip slots per player and custom skills from other plugins, to MCIdentityProfessions and the MCIdentity core on SpigotMC, PaperMC and Folia from one universal jar.

## Implemented Capabilities

- One API file, `MCIdentitySkillsProvider`, with custom skills and user skills under `skills/`: complete, see [[0008-one-api-file]]
- Profession restriction with fail-closed denial: complete, see [[profession-restriction]]
- Skill items defined in the item PDC: complete, see [[skill-item-pdc]]
- Ten permanent equip slots with menu and `/skill` subcommands: complete, see [[equipped-skills]]
- Storage on SQLite, MySQL, PostgreSQL, MongoDB and the central server: complete, see [[storage-backends]]
- MythicMobs casting through `MythicSkillCaster`: complete, see [[mythicmobs-integration]]
- MCAgents AI tools `get_my_equipped_skills` and `get_my_skill_cooldowns`: complete, see [[repository-map]]
- Shared code from MCLibs and MCIdentity: complete, see [[0006-shared-code-from-mclibs]]
- Publish and Release workflows: complete, see [Publish a Release](../skills/publish-release/SKILL.md)
- `/skill version check` and one check after every server start, through `PluginVersions` of MCLibs.
- `/skill ask` and `/skill chat`, and settings in the database of MCLibs: complete, see [[0010-settings-from-mclibs]]
- `/skill log`, and every change in the event and audit log of MCLibs: complete, see [[2026-12-28-event-and-audit-log]]

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | not run with Gradle on Java 25 since 0.20.0 | 2027-01-01 |

## Versions and Environment

- Project version 0.22.0: `project-version` in `gradle.properties`.
- Compiled against MCLibs 0.20.0 and MCIdentity 9.0.0 and MCIdentityProfessions 0.1.0: the module build files.
- Convention plugin `io.github.mcengine.build-logic` 0.6.0: `build.gradle`.
- Java 25 toolchain through the convention plugin ([[gradle-multi-project-rules]]).

## Last Change

- 2027-01-02: [[2027-01-02-skill-tools|Skill Item Tools]]
- [[2027-01-01-professions-add-on|Depend on MCIdentityProfessions]]
