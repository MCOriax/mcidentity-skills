# Developer API

Other plugins can compile against the published `mcidentity-skill-api` and
`mcidentity-skill-common` modules to read skill items and reuse the profession
restriction.

## Coordinates

The library modules are published to the GitHub Maven registry under the
`io.github.mcoriax` group:

| Artifact | Contents |
|---|---|
| `mcidentity-skill-api` | Pure Java contracts: the skill model and access decision types. |
| `mcidentity-skill-common` | Pure Java logic: profession matching and the access policy. |
| `mcidentity-skill-bukkit` | The Bukkit layer: PDC codec, listeners, commands, and the MythicMobs bridge. |

Declare them `compileOnly` and add `MCIdentitySkills` to your `plugin.yml` `depend` or
`softdepend` list; the server provides the classes at runtime.

```groovy
// build.gradle
dependencies {
    // MCIdentitySkills — provided by the server at runtime, so compileOnly only.
    compileOnly 'io.github.mcoriax:mcidentity-skill-api:0.1.0'
    compileOnly 'io.github.mcoriax:mcidentity-skill-common:0.1.0'
    compileOnly 'io.github.mcoriax:mcidentity-skill-bukkit:0.1.0'
}
```

> **Changed:** these artifactIds used to be the bare module names `api`,
> `common`, and `bukkit`. Every plugin in the `io.github.mcoriax` group published
> under those same coordinates, so nothing could depend on the core plugin and an
> add-on at once. The artifactId now matches the jar file name — for example
> `mcidentity-skill-api-0.1.0.jar` resolves as
> `io.github.mcoriax:mcidentity-skill-api`.

## Contracts

| Type | Module | Purpose |
|---|---|---|
| `SkillData` | `api` | What a skill item stores. A record, validated on construction: an instance always has a skill code and a profession. |
| `SkillAccess` | `api` | The outcome of a check. Exactly one constant allows; every other denies. `BASE_PROFESSION` is the denial for a player wearing the base `player` profession, which owns no skills at all. |
| `SkillAccessResult` | `api` | The outcome plus the required and active professions, so you can write your own message. |
| `ProfessionSource` | `api` | Supplies a player's active profession. The whole of what this plugin reads from MCIdentity. |
| `SkillAccessPolicy` | `api` | Decides whether a player may equip or use a skill item. |
| `DefaultSkillAccessPolicy` | `common` | The profession restriction itself, in pure Java. |
| `SkillItemCodec` | `bukkit` | Reads and writes skill data on an `ItemStack`. |

## Events

Both are cancellable and fire **after** the profession check has already passed,
so a listener never has to repeat it. Cancelling adds a restriction of your own;
set a cancel reason and the player is told it.

| Event | Fired when |
|---|---|
| `MCIdentitySkillEquipEvent` | A player is about to equip an allowed skill item. |
| `MCIdentitySkillUseEvent` | A player is about to cast an allowed skill item, before MythicMobs is consulted. |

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
