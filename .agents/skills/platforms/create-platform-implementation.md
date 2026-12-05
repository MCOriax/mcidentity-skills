---
name: Create a Platform Implementation
description: Add a new server platform module to MCIdentitySkill by supplying a scheduler and an entry point. Use when a platform beyond SpigotMC, PaperMC and Folia is needed.
tags:
  - agents/skill
  - area/platforms
related:
  - "[[folia-threading-model]]"
  - "[[engine-jar-export]]"
updated: 2026-12-05
---

# Create a Platform Implementation

Adds a platform module. Nothing about skills or the PDC changes.

## When to Use

- A new server platform must run the plugin.

## Prerequisites

- Read [[folia-threading-model]] and [[gradle-multi-project-rules]].

## Steps

1. Add the module under `platforms/` and include it in `settings.gradle`.
2. Declare dependencies. The platform API and MythicMobs are `compileOnly`, as are `api`, `common` and `bukkit`, because the engine jar shades those once.
3. Implement the core's `PlatformScheduler` for the platform's threading model, mapping entity-bound work onto whatever owns the entity there.
4. Add the entry point extending `AbstractMCIdentitySkillPlugin` and return the new scheduler from `createScheduler()`.
5. Add `plugin.yml` and `config.yml`, mirroring the `depend` and `softdepend` lists of `platforms/engine/src/main/resources/plugin.yml`.
6. Wire the engine: extend platform detection and bundle the module, keeping the single `plugin.yml` rule ([[engine-jar-export]]).
7. Add the structure test asserting the entry point is a concrete public `JavaPlugin` with lifecycle hooks.
8. Document the platform in `wiki/environments/installation.md`.

## Verification

```bash
./gradlew build
```

## Related

- [[repository-map|Repository Map]]
