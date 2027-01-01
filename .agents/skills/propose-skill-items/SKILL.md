---
name: propose-skill-items
description: Draft skill item definitions that fit a profession before building them. Use when asked for skill item ideas for a profession.
metadata:
  tags: agents/skill area/skill-items
  related: "create-skill-item skill-item-pdc"
  updated: "2026-12-24"
---

# Propose Skill Items

Produces item definitions as data. Behaviour is authored in MythicMobs, not in this plugin.

## When to Use

- A profession needs candidate skill items.

## Prerequisites

- The profession system code and the existing MythicMobs or custom skill codes.

## Steps

1. For each proposed item give: `display_name` (short, thematic, no colour codes), `skill_code` (the MythicMobs skill ID, `lower_snake_case`), `profession` (exactly the given system code), `cooldown_seconds` (integer, or `0` to leave cooldown to MythicMobs) and one sentence of rationale.
2. Restrict every item to exactly one profession. No wildcards.
3. Describe only what the skill is, not how it is implemented.
4. Propose nothing that needs state outside the item.
5. Build an accepted item with `/skill give <player> <skill> <profession> [cooldown]`.

## Verification

- Each proposal has all five fields and a profession that exists in MCIdentityProfessions.

## Related

- `.agents/items/skill-item-pdc.md`
