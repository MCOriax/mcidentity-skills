---
name: Provider and Custom Skills
description: Added MCIdentitySkillsProvider, custom skills from other plugins and the package rename.
tags:
  - agents/history
date: 2026-12-24
status: completed
updated: 2026-12-24
---

# Provider and Custom Skills

- Renamed the package to `io.github.mcoriax.mcidentityskills`. The item key namespace `mcidentityskill` did not change.
- Added `MCIdentitySkillsProvider`, `IdentitySkill` and `EquipResult` (moved from `SkillEquipService`).
- Requires MCIdentity 7.0.0.
- Cooldowns now ignore the letter case of the skill code.
- Breaking for other plugins: the package name, `SkillCooldowns` moved to `common`, `CreateSkillItem` removed.
