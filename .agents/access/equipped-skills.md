---
name: Equipped Skills
description: The MCIdentitySkill equip model, covering the ten slots, the permanence and no-duplicate rules, and the menu layout shared with MCIdentityRune.
tags:
  - agents/domain
  - area/access
related:
  - "[[profession-restriction]]"
  - "[[pdc-storage]]"
source-paths:
  - bukkit/
updated: 2026-12-05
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
* The rules live in the service, not the menu, so the menu click, `/skill equip` and any
  future API caller inherit them. Both callers share `util/EquipResultMessages`.
* Only an administrator can clear a slot (`adminClear`, `/skill clear`), to fix a bad row
  rather than to take a skill off. The backend itself performs whatever it is told.

## The menu mirrors MCIdentityRune

`SkillGuiLayout`: 54 slots, close button at 45, skill slots at inventory positions
10, 12, 14, 16, 29, 31, 33, 48, 50, 53 in that order. `SkillGuiLayoutTest` asserts the
positions literally so the two menus cannot drift apart; a layout change is a deliberate
test change.
