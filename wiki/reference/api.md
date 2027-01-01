# Developer API

Get `MCIdentitySkillsProvider` from Bukkit's services manager. It is the whole API: add
custom skills, check, read and equip skills, and create skill items.

```java
MCIdentitySkillsProvider skills =
        Bukkit.getServicesManager().load(MCIdentitySkillsProvider.class); // null when disabled
```

## Coordinates

The library modules are published to the GitHub Maven registry under the
`io.github.mcoriax` group:

| Artifact | Contents |
|---|---|
| `mcidentity-skills-api` | Pure Java contracts: the skill model and access decision types. |
| `mcidentity-skills-common` | Pure Java logic: profession matching and the access policy. |
| `mcidentity-skills-bukkit` | The Bukkit layer: PDC codec, listeners, commands, and the MythicMobs bridge. |

Declare them `compileOnly` and add `MCIdentitySkills` to your `plugin.yml` `depend` or
`softdepend` list; the server provides the classes at runtime.

```groovy
// build.gradle
dependencies {
    // MCIdentitySkills — provided by the server at runtime, so compileOnly only.
    compileOnly 'io.github.mcoriax:mcidentity-skills-api:0.20.0'
    compileOnly 'io.github.mcoriax:mcidentity-skills-common:0.20.0'
    compileOnly 'io.github.mcoriax:mcidentity-skills-bukkit:0.20.0'
}
```

The API types arrive with `mcidentity-skills-common`. Compiling against
`mcidentity-skills-bukkit` also needs the MCLibs, MCIdentity and MCIdentityProfessions libraries.

## Provider functions

| Function | Does |
|---|---|
| `registerSkill(IdentitySkill)`, `unregisterSkill(id)`, `hasSkill(id)` | Custom skills. An item with that skill code runs the handler on the player's thread instead of MythicMobs. |
| `checkSkill(uuid, SkillData)` | The profession restriction, with the reason. |
| `getEquippedSkills(uuid)`, `getEquippedItems(uuid)` | The ten slots as data or as stored items. |
| `equipHeldSkill(uuid, slot)` | Equips the main hand item, under the menu's rules. |
| `giveSkillItem(uuid, SkillData)` | Creates a skill item for an online player. |
| `getSkillCooldownMillis(uuid, code)` | The item cooldown left. |

## Contracts

| Type | Module | Purpose |
|---|---|---|
| `SkillData` | `api` | What a skill item stores. A record, validated on construction: an instance always has a skill code and a profession. |
| `SkillAccess` | `api` | The outcome of a check. Exactly one constant allows; every other denies. `BASE_PROFESSION` is the denial for a player wearing the base `player` profession, which owns no skills at all. |
| `SkillAccessResult` | `api` | The outcome plus the required and active professions, so you can write your own message. |
| `ProfessionSource` | `api` | Supplies a player's active profession. The whole of what this plugin reads from MCIdentityProfessions. |
| `SkillAccessPolicy` | `api` | Decides whether a player may equip or use a skill item. |
| `DefaultSkillAccessPolicy` | `common` | The profession restriction itself, in pure Java. |
| `IdentitySkill` | `api` | A custom skill: `id()` and `cast(UUID, SkillData)`. |
| `EquipResult` | `api` | The outcome of an equip. |
| `IMCIdentitySkillDB` | `api` | The storage of equipped skills. `SkillStorageFactory` in `common` creates one. |
| `SkillItemCodec` | `bukkit` | Reads and writes skill data on an `ItemStack`. |

## Events

Both are cancellable and fire **after** the profession check has already passed,
so a listener never has to repeat it. Cancelling adds a restriction of your own;
set a cancel reason and the player is told it.

| Event | Fired when |
|---|---|
| `MCIdentitySkillEquipEvent` | A player is about to equip an allowed skill item. |
| `MCIdentitySkillUseEvent` | A player is about to cast an allowed skill item, before the custom skill or MythicMobs runs. |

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

* No lookup of the skill items a player carries. The way to find them is to read the
  items in the inventory.
* No way to bypass the profession restriction.
* No function that casts a skill. A player casts by using the item.
* No way to empty a slot. Equipped skills are permanent.
