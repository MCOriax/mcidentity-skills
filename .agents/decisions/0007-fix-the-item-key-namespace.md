---
name: 0007 Fix the Item Key Namespace
description: Skill item keys use the constant namespace mcidentityskill, so renaming the plugin to MCIdentitySkills does not break existing items.
tags:
  - agents/decision
  - area/skill-items
date: 2026-12-22
status: accepted
related:
  - "[[skill-item-pdc]]"
  - "[[0002-store-the-skill-definition-in-the-item-pdc]]"
---

# 0007 Fix the Item Key Namespace

## Context

The owner renamed the plugin from MCIdentitySkill to MCIdentitySkills. `SkillItemKeys` built its keys from the plugin, so their namespace was the plugin name in lower case. After a rename no existing item would be recognized, neither in inventories nor in equipped slots, because the item is the only record of the skill.

## Decision

`SkillItemKeys` takes no plugin and uses the constant namespace `mcidentityskill`. Only the plugin name, the jar name, the data folder and the main class changed. Java packages, commands, permission nodes, artifact names, table names, central routes and default database names keep their old values.

## Consequences

- Items created before the rename keep working.
- Server owners rename the data folder themselves; the plugin does not move it.
- `SkillItemCodecTest` fails when the namespace changes.

## Evidence

- `bukkit/src/main/java/io/github/mcoriax/mcidentityskills/bukkit/pdc/SkillItemKeys.java`
- [[2026-12-22-optimize-plugin]]
