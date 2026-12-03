---
name: Storage Boundary
description: What MCIdentitySkill keeps in an item's persistent data container, what it keeps in its database tables, and why the two must not overlap.
---

# Storage Boundary

## The item is the skill definition

A skill's own definition (skill code, profession, display name, skin, cooldown) lives in
the `ItemStack` Persistent Data Container and nowhere else
([`../knowledge/skill-item-pdc.md`](../knowledge/skill-item-pdc.md)). Skill items can be
traded, dropped and stored; their data travels with them because it is them. Read the PDC
of the item at the moment of a check, never a copy.

## The database holds equipped slots

`identity_equipped_skills` records which skill item a player has equipped in which slot:
`player_uuid`, `slot_number`, `skill_item` (the whole item serialised to Base64 by
`bukkit/util/ItemStackSerializer`), `updated_at`, primary key `(player_uuid, slot_number)`.
The equip rules are in [`../knowledge/equipped-skills.md`](../knowledge/equipped-skills.md);
the backends are in [`storage-backends.md`](storage-backends.md).

The schema and `IMCIdentitySkillDB` also carry a skill-type registry, `identity_skills`
(`system_code`, `display_name`, `item`), behind `createSkill` and `getSkills`. No plugin
code calls them today; only the backend tests do. Do not start treating that registry as
the source of a skill's definition.

## Rules

* Never move a skill definition field into a table or into `config.yml`.
* Never cache parsed skill data against a player; the item can change between ticks.
* This plugin touches only `identity_equipped_skills` and `identity_skills`, never a table
  owned by the core plugin or another add-on.
