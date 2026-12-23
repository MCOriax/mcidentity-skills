---
name: Module Isolation
description: Constraint keeping api and common pure Java, with Minecraft and MythicMobs types confined to bukkit and platforms:engine.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[safe-degradation]]"
source-paths:
  - api/
  - common/
  - tools/
  - bukkit/
updated: 2026-12-22
---

# Module Isolation

Strict architectural constraint on module boundaries.

## Rule

* The `api`, `common` and `tools` modules are **pure Java**. They must never import a
  Bukkit, Paper, Spigot, Folia or MythicMobs type.
* All Minecraft-specific logic (reading and writing the PDC, listeners,
  commands, the MythicMobs bridge, the plugin class) is confined to the `bukkit` module.
  `platforms:engine` holds resources and no Java.
* Code that more than one plugin needs belongs in MCLibs or the MCIdentity libraries, never
  here ([[0006-shared-code-from-mclibs]]).

## Why

* The profession restriction is the plugin's core rule. Keeping it in `common`
  makes it unit-testable without booting a server or installing MythicMobs.
* Lets the same core run unchanged across SpigotMC, PaperMC, and Folia.
* Prevents MythicMobs API churn from leaking into the decision logic.

## Enforcement

* If core logic seems to need a Minecraft type, invert the dependency: expose a
  pure abstraction from `api` and implement it in `bukkit`. The active
  profession lookup is the reference example: `common` depends on the
  `ProfessionSource` interface, and `bukkit` binds it to the live MCIdentity
  plugin.
* Threading concerns belong to the MCLibs `PlatformScheduler`, not to `common`.
