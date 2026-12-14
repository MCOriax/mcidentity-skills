---
name: Project Status
description: Current state of the mcidentity-skill repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2026-12-05
---

# Project Status

> [!abstract] Snapshot
> `mcidentity-skill` is at version 0.9.1. It adds profession-restricted skill items that cast MythicMobs skills, and ten permanent equip slots per player, to the MCIdentity core plugin on SpigotMC, PaperMC and Folia from one universal jar.

## Implemented Capabilities

- Profession restriction with fail-closed denial: complete, see [[profession-restriction]]
- Skill items defined in the item PDC: complete, see [[skill-item-pdc]]
- Ten permanent equip slots with menu and `/skill` subcommands: complete, see [[equipped-skills]]
- Storage on SQLite, MySQL, PostgreSQL, MongoDB and the central server: complete, see [[storage-backends]]
- MythicMobs casting through `MythicSkillCaster`: complete, see [[mythicmobs-integration]]
- MCAgents AI tools `get_my_equipped_skills` and `get_my_skill_cooldowns`: complete, see [[repository-map]]
- Publish and Release workflows: complete, see [Publish a Release](../skills/publish-release/SKILL.md)

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | not run | 2026-12-05 |

## Versions and Environment

- Project version 0.9.1: `project-version` in `gradle.properties`.
- Core plugin compiled against, 5.0.0: `mcidentity-core-version` in `gradle.properties`.
- Convention plugin `io.github.mcengine.build-logic` 0.1.0 and Shadow 9.6.1: `build.gradle`.
- Java 25 toolchain through the convention plugin ([[gradle-multi-project-rules]]).

## Last Change

- [[2026-12-05-update-agent-docs|Update Agent Docs]]
