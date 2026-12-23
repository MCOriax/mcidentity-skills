# Skill Item Data (PDC)

A skill item is any `ItemStack` whose `ItemMeta` persistent data container
carries this plugin's keys. There is no registry of skill items and no database
row behind one: **an item is a skill item exactly when its PDC says so.**

## Keys

Every key has the fixed namespace `mcidentityskill`, so it reads as
`mcidentityskill:<key>` in NBT. The namespace is not the plugin name: items created
before the plugin was renamed to `MCIdentitySkills` keep working. Another plugin writing `profession` onto an item cannot be mistaken for
one of these.

| Key | Type | Required | Meaning |
|---|---|---|---|
| `skill_code` | `STRING` | yes | The MythicMobs skill ID cast when the item is used. |
| `profession` | `STRING` | yes | The MCIdentity profession system code allowed to hold and cast the item. |
| `display_name` | `STRING` | no | Human facing name shown in messages; falls back to the skill code. |
| `skill_skin` | `STRING` | no | Model ID used for the item's visual; falls back to `default`. |
| `cooldown_seconds` | `INTEGER` | no | Local re-use guard in seconds; absent or `0` leaves cooldown entirely to MythicMobs. |

## Normalization

* `profession` is stored lower-cased and trimmed, so an item created with
  `Miner` still matches a player playing `miner`.
* `skill_code` is trimmed but keeps its case, because MythicMobs resolves skill
  IDs itself.
* Text values are capped at 128 characters and `cooldown_seconds` is clamped to
  between 0 and 86400.

## Malformed items

An item carrying **some** of these keys but missing `skill_code` or `profession`
is malformed. Malformed items are always denied — never repaired, and never
treated as usable by everyone. A missing profession meaning "anyone may use
this" would invert the restriction the plugin exists to enforce.

An item carrying **none** of these keys is an ordinary item. The plugin has no
opinion about it and never blocks it.

## What this replaces

The skill system previously lived in the core MCIdentity plugin, backed by an
abilities table in its database. That table is gone. Consequences worth knowing:

* Skill items are ordinary items. They can be traded, dropped, stored in a
  chest, or carried between worlds, and their data goes with them.
* No row can be orphaned by a duplicated or destroyed item, and no lookup can
  disagree with what the player is holding.
* There is nothing to load at startup and nothing to migrate on upgrade.
* There is no way to ask "which skills does this player own" except by looking
  at their items — which is the same question, asked honestly.
