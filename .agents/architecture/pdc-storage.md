---
name: pdc-storage
description: The iron rule that all skill data lives in the item Persistent Data Container and never in a database.
---

# Architecture: PDC Storage

## Rule

**All skill data is stored in the `ItemStack` Persistent Data Container (PDC).**
This repository has no database, no schema, no migrations, and no abilities or
skills table. The item is the record.

## Why

* Skill items are ordinary items. They can be traded, dropped, stored in chests,
  and moved between worlds; their data travels with them because it *is* them.
* No row can be orphaned by a duplicated or destroyed item, and no lookup can
  disagree with what the player is holding.
* The core MCIdentity plugin stays focused on identity, stats, and sessions.
  Decoupling the skill system removed the abilities table from that schema, and
  reintroducing one here would undo the split.

## Enforcement

* Never add a JDBC driver, a Mongo driver, an ORM, a `.db` file, or a YAML store
  of skill records to this repository.
* Never cache skill data keyed by player or by identity UUID. Read the PDC of
  the item in hand at the moment of the check; that is the only source of truth.
* Configuration (`config.yml`) may hold plugin settings. It must never hold a
  registry of skill items.
* Write PDC keys through the shared key holder so every key is namespaced to
  this plugin and spelled once. See
  [`../knowledge/skill-item-pdc.md`](../knowledge/skill-item-pdc.md).
