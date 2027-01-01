---
name: Profession Restriction
description: How a skill item's profession is matched against the holder's active MCIdentityProfessions profession.
tags:
  - agents/domain
  - area/access
related:
  - "[[equipped-skills]]"
  - "[[mcidentity-integration]]"
source-paths:
  - common/
updated: 2026-12-05
---

# Profession Restriction

The plugin's central rule: **a player may equip or use a skill item only while
the profession of their currently worn MCIdentityProfessions profession matches the
`profession` stored in the item's PDC.**

## Matching

* Comparison is case-insensitive and ignores surrounding whitespace, because
  profession system codes are authored by hand in the MCIdentityProfessions settings
  files and in the `/skill` command.
* Comparison is otherwise **exact**. There is no wildcard, no `any`, no prefix
  match, and no list of alternates. A skill item belongs to exactly one
  profession.
* A blank or missing profession on the item is malformed, not permissive.

## Denial cases

Every one of these denies the action:

| Case | Why |
|---|---|
| Item has no `profession` | Malformed item; strictness wins. |
| Item has no `skill_code` | Nothing to cast; not a usable skill item. |
| Player has no worn profession cached | Unknown profession cannot be matched. |
| Active profession differs from the item's | The restriction itself. |
| Active profession is the reserved `player` base profession | The base profession owns no skills; answered before the comparison, so an item stamped `player` cannot grant it one. |

## Where the rule lives

The decision is pure Java in `common` so it can be tested without a server. The
`bukkit` module only supplies the two inputs — the parsed PDC data and the
active profession — and applies the outcome. Never re-implement the comparison
inside a listener.
