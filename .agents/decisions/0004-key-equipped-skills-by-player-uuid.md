---
name: 0004 Key Equipped Skills by Player UUID
description: Equipped skills belong to the player and access checks read only the worn profession.
tags:
  - agents/decision
  - area/access
date: 2026-11-14
status: accepted
related:
  - "[[mcidentity-integration]]"
  - "[[2026-11-14-profession-wearing]]"
---

# 0004 Key Equipped Skills by Player UUID

## Context

MCIdentity 5.0.0 gives each player one character keyed by their UUID, wearing one profession at a time.

## Decision

`identity_equipped_skills` is keyed by `player_uuid` on every backend. `DefaultSkillAccessPolicy` and `SkillEquipService` read only `IdentityProvider#getActiveProfession(UUID)` through `ProfessionSource`. No migration and no legacy support were added; the owner approved renaming the column in the create statement only.

## Consequences

- The minimum core version is 5.0.0 (`MINIMUM_CORE_VERSION`).
- Wearing the reserved `player` base profession denies every skill item and the menu.

## Evidence

- [[2026-11-14-profession-wearing]]
- [[mcidentity-integration]]
