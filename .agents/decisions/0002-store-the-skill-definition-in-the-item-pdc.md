---
name: 0002 Store the Skill Definition in the Item PDC
description: A skill's definition lives only in the item's PDC, and the database holds only equipped slots.
tags:
  - agents/decision
  - area/storage
date: 2026-08-28
status: accepted
related:
  - "[[pdc-storage]]"
  - "[[skill-item-pdc]]"
---

# 0002 Store the Skill Definition in the Item PDC

## Context

Skill items can be traded, dropped and stored, so their data must travel with them.

## Decision

Skill code, profession, display name, skin and cooldown live in the `ItemStack` PDC. The database table `identity_equipped_skills` records only which item a player equipped in which slot.

## Consequences

- No skill definition field goes into a table or `config.yml`.
- Parsed skill data is never cached against a player.
- Every PDC value is untrusted input ([[pdc-tampering]]).

## Evidence

- [[pdc-storage]]
- `bukkit/src/main/java/io/github/mcoriax/mcidentityskills/bukkit/pdc/`
