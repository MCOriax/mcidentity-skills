---
name: feature-implementation-steps
description: Build a feature in MCIdentitySkills bottom-up through api, common, bukkit and the engine module. Use for any change that adds behaviour.
metadata:
  tags: agents/skill area/features
  related: "module-isolation pdc-storage documentation-placement"
  updated: "2026-12-22"
---

# Implement a Feature

Adds behaviour layer by layer so each layer is testable before the next depends on it.

## When to Use

- A change adds or alters behaviour in any module.

## Prerequisites

- Decide where the data belongs ([[pdc-storage]]) and whether the behaviour belongs in a MythicMobs skill definition instead ([[mythicmobs-integration]]).

## Steps

1. Contract in `api`: add or extend the model or interface. No Bukkit, Folia or MythicMobs imports ([[module-isolation]]).
2. Logic in `common`: implement the decision in pure Java and unit test it. Profession matching and access decisions land here (`ProfessionMatcher`, `DefaultSkillAccessPolicy`).
3. PDC in `bukkit/pdc`: if the feature adds an item field, follow [Add a PDC Field](../add-pdc-field/SKILL.md).
4. Platform wiring in `bukkit`: listeners, commands, events and the MythicMobs bridge, following [[folia-threading-model]].
5. Registration in `MCIdentitySkillsPlugin`, and `plugin.yml` in `platforms:engine` when the feature needs an entry there.
6. Docs: update the wiki page named in [[documentation-placement]] and any `.agents/` file the change makes inaccurate ([Maintain Agent Docs](../maintain-agent-docs/SKILL.md)).

## Verification

```bash
./gradlew build
```

## Related

- [Build and Test](../build-and-test/SKILL.md)
