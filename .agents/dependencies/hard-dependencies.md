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
* Neither is ever bundled or shaded. The server provides both jars.
* Do not add a third hard dependency without an explicit decision from the user;
  every one of them is a server that cannot start without it.
* Optional integrations, if ever added, must be soft dependencies guarded by a
  presence check.
