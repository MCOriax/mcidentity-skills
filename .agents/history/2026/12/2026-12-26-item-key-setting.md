---
name: Item Key Setting
description: The key of the skill item seal is saved in the settings, not in a file.
tags:
  - agents/history
date: 2026-12-26
related:
  - "[[skill-item-pdc]]"
---

# Item Key Setting

- `SkillItemKeySource` saves a key it made in `skill_items.key`, encrypted by MCLibs. The file `item.key` is gone, because the owner wants no plugin to use files.
- Raised MCLibs to 0.10.0 and build-logic to 0.6.0.
