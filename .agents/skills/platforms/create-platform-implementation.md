---
name: Create a Platform Implementation
description: Steps for adding support for another server platform.
---

# Skill: Create a Platform Implementation

Adding a platform means supplying a scheduler and an entry point; nothing about
skills or the PDC changes.

## Steps

1. **Add the module** under `platforms/` and include it in `settings.gradle`.
2. **Declare dependencies.** The platform API and MythicMobs are `compileOnly`,
   as are `api`, `common`, and `bukkit` — the engine jar shades those once.
3. **Implement the core's `PlatformScheduler`** for the platform's threading model, mapping
   entity-bound work onto whatever owns the entity there.
4. **Add the entry point** extending `AbstractMCIdentitySkillPlugin` and
   returning the new scheduler from `createScheduler()`.
5. **Add `plugin.yml` and `config.yml`,** mirroring the engine's `depend` and
   `softdepend` lists.
6. **Wire the engine.** Extend platform detection and bundle the module, keeping
   the single-`plugin.yml` rule intact.
7. **Test.** Add the structure test asserting the entry point is a concrete
   public `JavaPlugin` with lifecycle hooks.
8. **Document** the platform in
   [`../../wiki/environments/installation.md`](../../../wiki/environments/installation.md).
