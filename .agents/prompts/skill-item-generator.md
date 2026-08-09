---
name: skill-item-generator
description: Few-shot template for proposing coherent skill items for a profession.
---

# Prompt: Skill Item Generator

Use this template to propose skill items that fit a profession's identity.

```text
Propose {count} skill items for the "{profession}" profession.

For each, give:
- display_name: short, thematic, no colour codes
- skill_code: the MythicMobs skill ID to cast, lower_snake_case
- profession: exactly "{profession}"
- cooldown_seconds: integer, or 0 to leave cooldown to MythicMobs
- rationale: one sentence on why it fits the profession

Constraints:
- Every item is restricted to exactly one profession. No wildcards.
- Describe only what the skill is, not how it is implemented — the behaviour
  is authored in MythicMobs, not in this plugin.
- Do not propose anything that would require storing state outside the item.
```

## Example

```text
display_name: Quarry Sense
skill_code: miner_quarry_sense
profession: miner
cooldown_seconds: 45
rationale: Ore detection reads as a miner's trained instinct rather than magic.
```
