---
name: Threading and Async Work
description: How MCIdentitySkill keeps blocking work off game threads and routes item and inventory work through its own Schedulers registry.
tags:
  - agents/domain
  - area/threading
related:
  - "[[pdc-read-budget]]"
source-paths:
  - bukkit/
  - platforms/
updated: 2026-12-05
---

# Threading and Async Work

Folia partitions the world into regions, each ticked by its own thread. There is no single
main thread, so every rule below is written for Folia and holds on Spigot and Paper too.

## Rules

* Never block a game or region thread: no sleep, no `join()` or `get()` on a future, no
  lock held across a call into MythicMobs, no polling to wait for MythicMobs.
* The restriction check has no I/O. The PDC read is in memory and the profession lookup is
  a synchronous RAM read from MCIdentity; never add an awaited database call to it.
* Event handlers already run on the owning region thread, so a check inside a listener
  needs no hop. Deferred item, inventory or player work, such as writing back after a
  database future completes, hops with `Schedulers.runForEntity(player, ...)`.
* Database work runs on the backends' `DatabaseTasks` pool; other off-thread work uses
  `Schedulers.runAsync`.

## The scheduler abstraction

* `bukkit` compiles against plain `spigot-api` and cannot reference Folia types, so it
  schedules through `PlatformScheduler`.
* `PlatformScheduler`, `PlatformTask` and `BukkitPlatformScheduler` come from the core
  plugin's `mcidentity-bukkit` artifact (`compileOnly`, provided at runtime).
  `platforms:foliamc` supplies `FoliaPlatformScheduler`; Spigot and Paper share the core's
  `BukkitPlatformScheduler`. `platforms:engine` (`EngineSchedulers`) installs the right one
  at enable time.
* `bukkit/scheduler/Schedulers` is this plugin's own registry, bound to its own `Plugin`
  instance. Never schedule through the core plugin's `Schedulers`. `SharedSchedulerTest`
  covers this.

## Review checklist for a change touching items, inventories or scheduling

1. Does it read or write an `ItemStack`, `ItemMeta`, PDC or inventory, and can you prove
   from the call site which thread runs it?
2. Is every deferred item write wrapped in `Schedulers.runForEntity`?
3. Does anything call `Bukkit.getScheduler()` directly instead of `Schedulers`?
4. Does anything block?
