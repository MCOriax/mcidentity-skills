---
name: hard-dependencies
description: Policy for the two hard plugin dependencies, MCIdentity and MythicMobs.
---

# Dependencies: Hard Plugin Dependencies

This plugin has exactly two hard dependencies, both declared under `depend:` in
every `plugin.yml` so the server enforces load order.

| Plugin | Owns | Without it |
|---|---|---|
| `MCIdentity` | The player's active identity and profession | Nothing to restrict against |
| `MythicMobs` | Every skill behaviour | Nothing to cast |

## Rules

* Both are verified at enable time. A missing plugin logs a severe message and
  disables this plugin — it never degrades into "allow everything".
* The minimum supported core version is **4.2.0**, the first release that exports
  `PlatformScheduler`, `PlatformTask` and `BukkitPlatformScheduler` from its
  `bukkit` module. They are `compileOnly` from the core's published
  `mcidentity-bukkit` and never shaded. On an older core the plugin logs a severe
  message and disables itself at enable time; it does not fail with a
  class-loading error.
* The `Schedulers` registry is not shared. It is owned by this plugin and bound
  to its own `Plugin` instance, so tasks are cancelled with the plugin that
  scheduled them. Never import the core's `Schedulers`.
* The `central` database type needs core **4.7.0** or newer: the HTTP transport is
  `CentralHttpClient` from the core's `common` module, resolved from the provider
  plugin at runtime. It is a `compileOnly` dependency and is never shaded; an
  older core makes the backend refuse with a clear message.
* Neither is ever bundled or shaded. The server provides both jars.
* Do not add a third hard dependency without an explicit decision from the user;
  every one of them is a server that cannot start without it.
* Optional integrations, if ever added, must be soft dependencies guarded by a
  presence check.
