# Requirements

What `MCIdentitySkill` must do, and what it must deliberately not do.

## Purpose

`MCIdentitySkill` is a standalone add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin. It adds **skill
items**: items that cast a MythicMobs skill and that only one profession may
hold and use.

The skill system used to live inside the core plugin, backed by an abilities
table in its database. It has been split out, and the storage went with it: the
core plugin now focuses purely on identity, stats, and session management.

## Functional requirements

| # | Requirement |
|---|---|
| R1 | A skill item stores all of its data in the `ItemStack` Persistent Data Container. |
| R2 | The PDC of every skill item carries a `profession` string. |
| R3 | The PDC of every skill item carries a `skill_code` naming a MythicMobs skill. |
| R4 | A player may equip a skill item only while their active MCIdentity profession matches the item's `profession`. |
| R4a | The plugin requires MCIdentity `4.2.0` or newer, and disables itself with an error at startup when an older core is installed. |
| R5 | A player may use (cast) a skill item only under the same condition. |
| R6 | Using an allowed skill item asks MythicMobs to cast its skill for that player. |
| R7 | A denied action tells the player which profession the item requires. |
| R8 | An item missing `profession` or `skill_code` is malformed and is always denied. |
| R9 | The plugin runs on SpigotMC, PaperMC, and Folia from one universal jar. |
| R10 | A player wearing the base `player` identity may never equip or use a skill item, whatever profession the item asks for, and has no skill menu. |
| R11 | A player's whole command surface is a bare `/skill`, which opens the menu they equip in. Every subcommand is administrative. |
| R12 | An identity may hold a given `skill_code` in at most one slot. Equipping a skill it already holds is refused. |

## Non-functional requirements

| # | Requirement |
|---|---|
| N1 | The database stores equipped-slot assignments only. No skills registry table exists, and a skill item's own data still lives in its persistent data container. |
| N2 | No skill behaviour is implemented here; MythicMobs owns all of it. |
| N3 | Restriction checks never block a game or region thread. |
| N4 | Restriction logic is pure Java and unit-testable without a running server. |
| N5 | Item data is treated as untrusted input and validated before use. |
| N6 | Restriction checks fail closed: anything unknown denies. |

## Out of scope

* Identities, stats, EXP, professions themselves, and session management — all
  owned by the core MCIdentity plugin.
* Damage, targeting, particles, and effect timing — all owned by MythicMobs.
* Any persistence of who owns which skill. The item is the record.
