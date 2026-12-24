---
name: 0008 One API File
description: MCIdentitySkillsProvider holds the whole API, and other plugins can register custom skills through it.
tags:
  - agents/decision
  - area/api
date: 2026-12-24
status: accepted
related:
  - "[[skill-provider-contract]]"
---

# 0008 One API File

## Context

Other plugins had no entry point: they built policies and storage from parts. The owner asked for one API file in every plugin and for custom skills brought by other plugin jars.

## Decision

`common/.../MCIdentitySkillsProvider` is the only API file, registered with Bukkit's services manager. It only guards and delegates. `IdentitySkill` handlers registered there run for items with their id; every other code goes to MythicMobs. The same checks apply to both.

## Consequences

- A handler wins over a MythicMobs skill of the same name.
- A plugin unregisters its skills in `onDisable`; the handler interface carries no owner.
- A new API function goes in the provider, its work in a class beside it, and a `skills/` file.
