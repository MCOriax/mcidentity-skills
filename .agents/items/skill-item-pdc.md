---
name: Skill Item PDC Layout
description: The persistent data container layout of a skill item, its keys, and their types.
tags:
  - agents/domain
  - area/items
related:
  - "[[pdc-read-budget]]"
  - "[Add a PDC Field](../skills/add-pdc-field/SKILL.md)"
source-paths:
  - bukkit/
updated: 2026-12-25
---

# Skill Item PDC Layout

A skill item is any `ItemStack` whose `ItemMeta` persistent data container
carries this plugin's keys. There is no registry of skill items — an item is a
skill item exactly when its PDC says so.

## Keys

Every key has the fixed namespace `mcidentityskill` (`mcidentityskill:<key>`), so no other
plugin can collide with it and no key of ours can be mistaken for a vanilla tag. The
namespace never follows the plugin name ([[0007-fix-the-item-key-namespace]]).

| Key | Type | Required | Meaning |
|---|---|---|---|
| `skill_code` | `STRING` | yes | The MythicMobs skill ID cast when the item is used. |
| `profession` | `STRING` | yes | The MCIdentityProfessions profession system code allowed to hold and cast the item. |
| `display_name` | `STRING` | no | Human facing name shown in messages; falls back to the skill code. |
| `skill_skin` | `STRING` | no | Model ID used for the item's visual; falls back to the default skin. |
| `cooldown_seconds` | `INTEGER` | no | Local re-use guard in seconds; `0` or absent leaves cooldown entirely to MythicMobs. |
| `seal` | `STRING` | yes | HMAC-SHA-256 over all other values, from `SkillItemSeal` in `common`. |

## Rules

* `skill_code` and `profession` are both mandatory. An item carrying one but not
  the other is **malformed**, and a malformed item is always denied — never
  treat a missing profession as "allowed for everyone".
* An item without a valid `seal` is malformed too. The key comes from `SkillItemKeySource`:
  `skill_items.key`, then `MCIDENTITY_SKILLS_ITEM_KEY`, then a random key that is saved in the setting.
* Read the PDC of the item in hand at the moment of the check; the read budget is in
  [[pdc-read-budget]].
* Values are player-visible text, not trusted input. Normalize before comparing
  and never interpolate a PDC value into a command string.
* Add a new field only by extending the shared key holder and this table
  together, following
  [Add a PDC Field](../skills/add-pdc-field/SKILL.md).
