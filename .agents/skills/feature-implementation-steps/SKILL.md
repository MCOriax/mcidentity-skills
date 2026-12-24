---
name: feature-implementation-steps
description: Build a feature in MCIdentitySkills bottom-up through api, common, bukkit and the engine module. Use for any change that adds behaviour.
metadata:
  tags: agents/skill area/features
  related: "module-isolation pdc-storage documentation-placement"
  updated: "2026-12-24"
---

# Implement a Feature

Adds behaviour layer by layer so each layer is testable before the next depends on it.

## When to Use

- A change adds or alters behaviour in any module.

## Prerequisites

- A skill's definition lives in the item PDC; the database holds only equipped slots.
- Skill effects (damage, particles, targeting) belong in MythicMobs or in another plugin's custom skill, not here.

## Steps

1. Contract in `api`: add or extend the model or interface. No Bukkit, Folia or MythicMobs imports; the same holds for `common` and `tools`.
2. Logic in `common`: implement the decision in pure Java and unit test it. Profession matching and access decisions land here (`ProfessionMatcher`, `DefaultSkillAccessPolicy`).
3. PDC in `bukkit/pdc`: if the feature adds an item field, follow [Add a PDC Field](../add-pdc-field/SKILL.md).
4. Platform wiring in `bukkit`: listeners, commands, events and the MythicMobs bridge. Never block a game thread; reach a player through `PlatformScheduler`. Other plugins need it? Add a provider function.
5. Registration in `MCIdentitySkillsLifecycle`, and `plugin.yml` in `platforms:engine` when the feature needs an entry there.
6. Docs: update the matching page under `wiki/`, the `skills/` file that shows a changed function, and any `.agents/` file the change makes inaccurate ([Maintain Agent Docs](../maintain-agent-docs/SKILL.md)).

## Verification

```bash
./gradlew build
```

## Related

- [Build and Test](../build-and-test/SKILL.md)
