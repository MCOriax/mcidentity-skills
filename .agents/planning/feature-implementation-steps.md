---
name: Feature Implementation Steps
description: Bottom-up planning template for implementing a feature in this repository.
---

# Planning: Feature Implementation Steps

Work bottom-up so each layer is testable before the next depends on it.

1. **Contract (`api`).** Add or extend the pure model type or interface. No
   Bukkit, Folia, or MythicMobs imports.
2. **Logic (`common`).** Implement the decision in pure Java and unit test it.
   Profession matching and access decisions always land here.
3. **PDC (`bukkit`).** Extend the key holder and the codec if the feature adds a
   field, keeping [`../knowledge/skill-item-pdc.md`](../knowledge/skill-item-pdc.md)
   in step.
4. **Platform wiring (`bukkit`).** Listeners, commands, events, and the
   MythicMobs bridge. Schedule item writes through `PlatformScheduler`.
5. **Entry points (`platforms:*`).** Only if the feature needs new registration
   or a new `plugin.yml` entry.
6. **Docs.** Update the matching `wiki/` page and `INDEX.md` in the same pull
   request, and bump the version.

## Before starting

* Confirm the feature does not require storage. If it seems to, re-read
  [`../architecture/pdc-storage.md`](../architecture/pdc-storage.md) — the answer
  is a PDC field or a config setting, not a table.
* Confirm the behaviour belongs here and not in a MythicMobs skill definition.
