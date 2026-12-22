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
