---
name: 0003 Treat MythicMobs as a Soft Dependency
description: MythicMobs is declared under softdepend so the plugin loads and writes its config without it.
tags:
  - agents/decision
  - area/integrations
date: 2026-11-13
status: accepted
related:
  - "[[hard-dependencies]]"
  - "[[2026-11-13-mythicmobs-softdepend]]"
---

# 0003 Treat MythicMobs as a Soft Dependency

## Context

With MythicMobs under `depend`, a server without it refused to load the plugin, so `onEnable` never ran and no data folder was written.

## Decision

MythicMobs moves to `softdepend` in the engine, spigotmc, papermc and foliamc `plugin.yml`. `HardDependencies.verify` fails only on a missing or too old MCIdentity. `MythicSkillCaster` checks MythicMobs is enabled before touching any of its classes.

## Consequences

- Without MythicMobs every cast is refused and the reason is logged once.
- Never add another hard dependency without an explicit owner decision.

## Evidence

- `platforms/engine/src/main/resources/plugin.yml`
- [[2026-11-13-mythicmobs-softdepend]]
