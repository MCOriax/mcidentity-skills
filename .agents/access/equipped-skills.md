---
name: Equipped Skills
description: The MCIdentitySkills equip model, covering the ten slots, the permanence and no-duplicate rules, and the menu layout shared with MCIdentityRune.
tags:
  - agents/domain
  - area/access
related:
  - "[[profession-restriction]]"
  - "[[pdc-storage]]"
source-paths:
  - bukkit/
updated: 2026-12-24
---

# Equipped Skills

## Slots

A player has ten skill slots; slot 10 is the ultimate slot (`SkillGuiLayout.ULTIMATE_SLOT`).
Slots are stored per player in `identity_equipped_skills`
([[pdc-storage]]).

## Rules in `SkillEquipService`

* **An equipped skill is permanent.** A player may fill an empty slot but may never empty
  or replace a filled one.
* **A skill is held once.** A player may not carry the same skill code in two slots
  (`EquippedSkillCodes` does the comparison).
* The profession restriction applies to every equip
  ([[profession-restriction]]).
* One equip per player runs at a time (`EquipResult.BUSY`), because the held-once check only
  sees what is stored.
* The item leaves the main hand on the player's thread before the insert and comes back
  when the insert was refused or failed. Never take it after the write: the player could
  have moved it.
* The rules live in the service, not the menu, so the menu click, `/skill equip` and
  `MCIdentitySkillsProvider#equipHeldSkill` inherit them. Both callers share `util/EquipResultMessages`.
* The insert never replaces a filled slot, so the rule also holds between two servers
  ([[storage-backends]]).
* No command or API clears a slot. `/skill clear` strips the held item, not a slot; a bad
  row is corrected in the database.

## The menu mirrors MCIdentityRune

`SkillGuiLayout`: 54 slots, close button at 45, skill slots at inventory positions
10, 12, 14, 16, 29, 31, 33, 48, 50, 53 in that order. `SkillGuiLayoutTest` asserts the
positions literally so the two menus cannot drift apart; a layout change is a deliberate
test change.
