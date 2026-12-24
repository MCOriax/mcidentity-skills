---
name: MythicMobs Integration
description: How skill items reach MythicMobs, and the boundary this plugin must not cross.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[safe-degradation]]"
source-paths:
  - bukkit/
updated: 2026-12-24
---

# MythicMobs Integration

MythicMobs is a **soft dependency**. It owns every skill behaviour; this plugin
owns only who may cast what.

## The boundary

* The `skill_code` stored in a skill item's PDC is a MythicMobs skill ID.
  Casting an item means asking MythicMobs to run that skill with the player as
  the caster.
* Never implement damage, targeting, particles, projectiles, or effect timing in
  this repository. If a feature request needs one of those, it is a MythicMobs
  skill configuration change, not a code change here.
* Keep the mapping data-driven — skill IDs come from the item, never from a
  hardcoded table.

## Custom skills

A `skill_code` that matches a skill another plugin registered runs that `IdentitySkill`
instead. Profession, event and cooldown checks happen first and are the same for both. The
handler runs on the player's thread. MythicMobs does not need to be installed for it.

## Failure handling

* MythicMobs being absent is a runtime refusal, not a startup failure. It is
  listed under `softdepend` so it enables first when present. Without it the
  plugin enables and writes its data folder; `MythicSkillCaster` checks that
  MythicMobs is enabled before touching any MythicMobs class, refuses every cast,
  and logs the reason once. A skill is never let through, only never cast.
* An unknown or misspelled skill ID is a **runtime** condition and must degrade
  safely: log it, tell the player the skill could not be cast, and never let the
  exception escape onto the game thread. See
  [[safe-degradation]].
* Access MythicMobs through the single bridge class in `bukkit`. No listener or
  command should import a MythicMobs type directly.
