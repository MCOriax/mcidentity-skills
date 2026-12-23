# Equipped Skill Storage

[← Back to README](../../README.md)

A skill item carries its own definition in its persistent data container: the
skill code, the profession allowed to use it, the cooldown, and the texture.
None of that is in a database, and none of it should be.

What *is* stored is narrower — **which item a player has equipped in which
slot**.

## The table

### `identity_equipped_skills` — what a player has equipped

| Column | Contents |
|---|---|
| `player_uuid` | The player the slot belongs to: the player's own UUID. |
| `slot_number` | The slot, `1`–`10`. Slot `10` is the ultimate slot. |
| `skill_item` | The equipped item, serialised to Base64. |
| `updated_at` | When the row was written. |

`(player_uuid, slot_number)` is the primary key, so a slot holds at most one
skill. There is **no foreign key** onto an MCIdentity table, which is what lets
the two plugins be backed by different databases.

Databases created before 0.10.0 also hold an unused `identity_skills` table. The
plugin no longer uses it, and never drops it.

### Why the item, and not a reference

The item *is* the record. A reference into a registry would be a second copy of
a skill's definition, and two copies can disagree. Storing the serialised item
means an equipped skill is exactly the item that was equipped.

The column is `TEXT` (`LONGTEXT` on MySQL) because a serialised `ItemStack` with
a populated data container runs to kilobytes.

## Backends

Selected with `database.type` in `config.yml`, matching the set the core plugin
and the other add-ons offer:

- **SQLite** (default) — a zero-configuration local file.
- **MySQL** / MariaDB
- **PostgreSQL**
- **MongoDB** — one document per player.
- **Central server** — the MCIdentity central REST server, so a whole network
  shares one set of equipped skills.

The SQL backends share every query and differ only in connection settings, column
type and insert syntax. Schema creation is idempotent and runs on every start. When it
fails, the plugin logs it and tries again. Every backend runs its calls on its own
worker threads, and stopping the server waits for writes that are still queued.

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
| `PUT /v1/identities/:uuid/skills/:slot` | Equip one slot. |
| `GET /health` | Startup reachability check. |

> **Known limit.** The central server accepts at most 255 characters for a slot, and a
> serialised item is longer, so equipping on `central` fails and the player keeps the
> item. Share a MySQL, PostgreSQL or MongoDB database between servers instead.

## An equipped skill is permanent

A player may fill an empty slot. A player may never empty a filled one.

- The menu cancels every click, so a filled slot cannot be dragged out.
- The database write itself skips an occupied slot, so no command, API or second
  server can replace one either.

No command empties a slot. An administrator corrects a bad row in the database.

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

A failed read or write is logged and never taken for an answer:

- The menu does not open, and the player is told that the skills could not be read.
- An equip is refused, and the player keeps the item. When the player has left by then,
  the log holds the serialised item.
- A failed schema creation is tried again.
