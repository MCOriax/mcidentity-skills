---
name: folia-threading-model
description: Folia's regionised threading and the PlatformScheduler abstraction used to stay correct on it.
---

# Knowledge: Folia Threading Model

Folia partitions the world into independently ticking regions, each owned by its
own thread. There is no single "main thread".

## Consequences for this plugin

* Reading or writing an item's PDC, changing an inventory, or cancelling an
  event must happen on the thread owning the player. Use
  `Schedulers.runForEntity(player, ...)`.
* Event handlers already run on the owning region thread, so a restriction check
  inside a listener needs no hop. A hop is needed when work is deferred, for
  example writing a modified item back after an async step.
* Anything genuinely off-thread goes through `Schedulers.runAsync`.

## The abstraction

* `bukkit` targets the plain spigot-api and cannot reference Folia types, so it
  schedules through `PlatformScheduler`.
* `platforms:foliamc` supplies `FoliaPlatformScheduler`; Spigot and Paper share
  `BukkitPlatformScheduler`. The universal engine jar detects the server at
  enable time and installs the right one.
* This registry is owned by MCIdentitySkill and bound to its own `Plugin`
  instance. Never schedule through the core plugin's registry.
