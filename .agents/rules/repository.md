---
name: repository-rules
description: Rules specific to the MCIdentitySkill add-on plugin repository.
---

# Repository-specific rules — mcidentity-skill

This repository is the **MCIdentitySkill Minecraft plugin**: a Gradle
multi-project build (`api`, `common`, `bukkit`, `platforms:*`) that ships
profession restricted skill items across SpigotMC, PaperMC, and Folia. It is an
**add-on** to the core MCIdentity plugin, not a fork of it. Read
[`INDEX.md`](INDEX.md) for the module and package layout before making changes.

## Rules

* **No storage.** Skill data lives in the item's Persistent Data Container and
  nowhere else. Never add a database, a schema, a cache of skill records, or a
  flat file store. See
  [`../architecture/pdc_storage.md`](../architecture/pdc_storage.md).
* **No behaviour.** MythicMobs implements every skill effect. This plugin
  resolves a skill ID and asks MythicMobs to cast it. See
  [`../knowledge/mythicmobs_integration.md`](../knowledge/mythicmobs_integration.md).
* **Profession restriction is strict.** A skill item is usable only while the
  holder's active MCIdentity profession matches the item's `profession` exactly.
  Deny on any doubt. See
  [`../knowledge/profession_restriction.md`](../knowledge/profession_restriction.md).
* **Module boundaries.** Keep `api` and `common` pure Java; confine platform
  types to `bukkit` and `platforms:*`. See
  [`../architecture/module_isolation.md`](../architecture/module_isolation.md).
* **Async + Folia.** Never block the game thread; route item and inventory work
  through the `PlatformScheduler`. See
  [`../performance/async_first_policy.md`](../performance/async_first_policy.md).
* **Bottom-up changes.** Define contracts in `api` before implementing in
  `common`/`bukkit`. See
  [`../planning/feature_implementation_steps.md`](../planning/feature_implementation_steps.md).
* **Docs and index.** Keep the `wiki/` pages and `INDEX.md` current with any
  structural or user-facing change.
