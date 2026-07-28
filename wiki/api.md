# Developer API

Other plugins can compile against the published `api` and `common` modules to
read skill items and reuse the profession restriction.

## Coordinates

The library modules are published to the GitHub Maven registry under the
`io.github.mcoriax` group:

| Artifact | Contents |
|---|---|
| `mcidentity-skill-api` | Pure Java contracts: the skill model and access decision types. |
| `mcidentity-skill-common` | Pure Java logic: profession matching and the access policy. |
| `mcidentity-skill-bukkit` | The Bukkit layer: PDC codec, listeners, commands, and the MythicMobs bridge. |

Declare them `compileOnly` and add `MCIdentitySkill` to your `plugin.yml`
`depend` or `softdepend` list; the server provides the classes at runtime.

## Design guarantees

* **Pure Java boundary.** Nothing in `api` imports a Bukkit, Folia, or
  MythicMobs type, so an integrator can reason about a skill without a server.
* **Explicit outcomes.** An access check reports *why* it denied — the
  profession the item requires and the one the player has — rather than a bare
  boolean, so callers can build their own messages.
* **Optional over null.** Absent data is `Optional.empty()`.
* **Stable record shape.** Renaming a component of the skill model breaks
  callers, so the shape is treated as stable once released.

## What the API does not offer

* No lookup of "which skills does this player own". That question has no answer
  in this architecture — a player owns exactly the skill items in their
  inventory, and the way to find them is to read the items.
* No way to bypass the profession restriction.
* No skill execution API. Casting is MythicMobs' surface, not this plugin's.
