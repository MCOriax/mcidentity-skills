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
| `profession` | `STRING` | yes | The MCIdentityProfessions profession system code allowed to hold and cast the item. |
| `display_name` | `STRING` | no | Human facing name shown in messages; falls back to the skill code. |
| `skill_skin` | `STRING` | no | Model ID used for the item's visual; falls back to `default`. |
| `cooldown_seconds` | `INTEGER` | no | Local re-use guard in seconds; absent or `0` leaves cooldown entirely to MythicMobs. |
| `seal` | `STRING` | yes | HMAC-SHA-256 over the five values above. Only this plugin can write it. |

## Normalization

* `profession` is stored lower-cased and trimmed, so an item created with
  `Miner` still matches a player playing `miner`.
* `skill_code` is trimmed but keeps its case, because MythicMobs resolves skill
  IDs itself.
* Text values are capped at 128 characters and `cooldown_seconds` is clamped to
  between 0 and 86400.

## The seal

A player in creative mode can send any item data to the server. So the plugin writes a
seal with a secret key on every item it makes, and refuses an item whose seal is missing or
does not fit its values. Create skill items with `/skill give` or
`MCIdentitySkillsProvider#giveSkillItem`; an item made with `/give` or an NBT editor does
not work. The key is described in [Environment & Configuration](../environments/env.md#key-of-the-skill-items).

## Malformed items

An item carrying **some** of these keys but missing `skill_code` or `profession`
is malformed, and so is one without a valid `seal`. Malformed items are always denied — never repaired, and never
treated as usable by everyone. A missing profession meaning "anyone may use
this" would invert the restriction the plugin exists to enforce.

An item carrying **none** of these keys is an ordinary item. The plugin has no
opinion about it and never blocks it.

