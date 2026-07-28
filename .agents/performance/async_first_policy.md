---
name: async-first-policy
description: Rules keeping the game thread free and item writes on the correct thread.
---

# Performance: Async-First Policy

## Rules

* Never block a game or region thread. There is no I/O in this plugin's hot
  path — the PDC read is in-memory — so any blocking call is a design mistake.
* The profession lookup is a synchronous RAM read from MCIdentity's session
  cache. Keep it that way: never introduce an awaited database call into an
  event handler.
* Item and inventory mutations go through `Schedulers.runForEntity(player, ...)`
  when they are deferred; inside a listener the handler already runs on the
  owning thread.
* Genuinely long work uses `Schedulers.runAsync`, and anything it produces hops
  back to the owning thread before touching an item.

## Anti-patterns

* Scanning a player's whole inventory on every tick or every move event.
* Re-parsing the PDC of the same item several times within one check.
* Sleeping or polling to wait for MythicMobs.
