# Equipped Skill Storage

[← Back to README](../README.md)

A skill item carries its own definition in its persistent data container: the
skill code, the profession allowed to use it, the cooldown, and the texture.
None of that is in a database, and none of it should be.

What *is* stored is narrower — **which item an identity has equipped in which
slot**.

## The table

| Column | Contents |
|---|---|
| `identity_uuid` | The identity the slot belongs to. Never a player UUID. |
| `slot_number` | The slot, `1`–`10`. Slot `10` is the ultimate slot. |
| `skill_item` | The equipped item, serialised to Base64. |
| `updated_at` | When the row last changed. |

`(identity_uuid, slot_number)` is the primary key, so a slot holds at most one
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

Selected with `database.type` in `config.yml`:

- **SQLite** (default) — a zero-configuration local file.
- **MySQL** / MariaDB
- **PostgreSQL**

All three share every query through `AbstractSqlSkillDB` and differ only in
schema DDL and upsert syntax. Schema creation is idempotent and runs on every
start.

## An equipped skill is permanent

A player may fill an empty slot. A player may never empty a filled one.

- The menu cancels every click, so a filled slot cannot be dragged out.
- `SkillEquipService` refuses to write to an occupied slot, so no command or API
  path can replace one either.

An administrator can clear a slot to correct a bad row. That is the only way a
slot is ever emptied, and it is deliberately not reachable by a player.

## Failure behaviour

Reads fall back to "nothing equipped" and writes complete after logging, so a
briefly unreachable database degrades the menu rather than breaking the server.
Only schema creation fails loudly, because a server with no schema cannot store
anything.
