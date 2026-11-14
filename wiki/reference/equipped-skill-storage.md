# Equipped Skill Storage

[← Back to README](../../README.md)

A skill item carries its own definition in its persistent data container: the
skill code, the profession allowed to use it, the cooldown, and the texture.
None of that is in a database, and none of it should be.

What *is* stored is narrower — **which item a player has equipped in which
slot**.

## Two tables

### `identity_skills` — the type registry

Mirrors `identity_runes` in MCIdentityRune exactly.

| Column | Contents |
|---|---|
| `id` | Surrogate key. |
| `system_code` | The unique skill code. |
| `display_name` | The human facing name. |
| `item` | An optional item template, serialised to Base64. |

Registering a type does not give it to anybody — it declares that the type
exists, so a skill can be handed out, inspected, or browsed as a real item
later.

The registry and the equipped slots are **independent**. A type existing does
not equip it, and equipping does not require a registered type: a slot stores
the item outright, so the two can never contradict each other.

### `identity_equipped_skills` — what a player has equipped

| Column | Contents |
|---|---|
| `player_uuid` | The player the slot belongs to: the player's own UUID. |
| `slot_number` | The slot, `1`–`10`. Slot `10` is the ultimate slot. |
| `skill_item` | The equipped item, serialised to Base64. |
| `updated_at` | When the row last changed. |

`(player_uuid, slot_number)` is the primary key, so a slot holds at most one
skill. There is **no foreign key** onto an MCIdentity table, which is what lets
the two plugins be upgraded, or backed by different databases, independently.

### Why the item, and not a reference

The item *is* the record. Storing a reference into a registry would create a
second copy of a skill's definition, and two copies can disagree — an item
edited by an admin would no longer match the row claiming to describe it.
Storing the serialised item means an equipped skill is exactly the item that was
equipped.

The column is `TEXT` (`LONGTEXT` on MySQL) because a serialised `ItemStack` with
a populated data container runs to kilobytes. A bounded `VARCHAR` would truncate
it into something that no longer decodes.

## Backends

Selected with `database.type` in `config.yml`, matching the set the core plugin
and the other add-ons offer:

- **SQLite** (default) — a zero-configuration local file.
- **MySQL** / MariaDB
- **PostgreSQL**
- **MongoDB** — one document per player.
- **Central server** — the MCIdentity central REST server, so a whole network
  shares one set of equipped skills.

The three SQL dialects share every query through `AbstractSqlSkillDB` and differ
only in schema DDL and upsert syntax. Schema creation is idempotent and runs on
every start. Every backend, MongoDB included, runs its calls on its own worker
pool through `DatabaseTasks`: a failed write is logged, a failed read is logged
and returns an empty result, and a failed schema step fails startup's check.

### MongoDB

One document per player, holding an `equipped_skills` sub-document of slot
number to Base64 item. There is no second collection — a slot holds the item
itself, so nothing else needs storing.

Each slot is written as its own field rather than by replacing the sub-document,
so a concurrent write to another slot cannot be lost.

### Central server

Every operation is a JSON call over one pooled HTTP client, carrying the bearer
token from `central_server.token`. Redirects are never followed, so the token
can only reach the configured host.

| Call | Purpose |
|---|---|
| `GET /v1/identities/:uuid/skills` | Read the equipped slots; `:uuid` is the player's UUID. |
| `PUT /v1/identities/:uuid/skills/:slot` | Equip or clear one slot. |
| `GET /health` | Startup reachability check. |

> **Not yet served.** These paths are what this client calls; the central server
> does not implement them yet. Point `database.type` at `central` only once it
> does.

## An equipped skill is permanent

A player may fill an empty slot. A player may never empty a filled one.

- The menu cancels every click, so a filled slot cannot be dragged out.
- `SkillEquipService` refuses to write to an occupied slot, so no command or API
  path can replace one either.

An administrator can clear a slot to correct a bad row. That is the only way a
slot is ever emptied, and it is deliberately not reachable by a player.

## A skill is held once

A player may hold a given `skill_code` in at most one slot. Equipping a skill
it already holds is refused, so the slots are a set of distinct skills rather
than somewhere to stack one skill for extra effect.

The check reads the code out of each filled slot's item, because the item is
where a skill's code lives — no column records it, and adding one would put the
row and the item in a position to disagree.

Two things count as "already held" even though neither is a plain match:

- **A differently spelled code.** Codes are compared trimmed and lower-cased, so
  `Quarry_Sense` and `quarry_sense` are one skill, not two.
- **A slot whose item cannot be decoded.** Its code is unknowable, so the equip
  is refused rather than allowed on an unchecked assumption. This is the same
  fail-closed rule the profession restriction follows.

## Failure behaviour

Reads fall back to "nothing equipped" and writes complete after logging, so a
briefly unreachable database degrades the menu rather than breaking the server.
Only schema creation fails loudly, because a server with no schema cannot store
anything.
