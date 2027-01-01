---
name: create-skill-item
description: Produce an item that casts a MythicMobs skill and is restricted to one profession. Use when authoring or testing a skill item.
metadata:
  tags: agents/skill area/skill-items
  related: "skill-item-pdc profession-restriction mythicmobs-integration"
  updated: "2026-12-24"
---

# Create a Skill Item

Produces an item whose PDC carries a MythicMobs skill code and exactly one profession.

## When to Use

- A skill item must be built in code or in a test.

## Prerequisites

- A skill code: a MythicMobs skill ID, or the id of a custom skill another plugin registers.
- A profession system code registered in MCIdentityProfessions, spelled as in its settings.

## Steps

1. Confirm the skill exists. An item pointing at a missing code is refused at cast time, not at creation.
2. Confirm the profession exists.
3. Build the item with `bukkit/SkillItemFactory#create(SkillData)`. It writes the PDC keys through `SkillItemCodec`; `skill_code` and `profession` are both mandatory.
4. Read the item back through `SkillItemCodec` and assert the parsed model equals what was written.
5. Check the restriction: with a matching worn profession the item equips and casts. With any other profession, none, or the base `player` profession, both are denied.

## Verification

```bash
./gradlew :bukkit:test
```

## Troubleshooting

> [!warning] Do not record the item anywhere outside the item
> Add no per-item config entry, registry or lookup table. Never grant access when the profession key is missing.

## Related

- [Add a PDC Field](../add-pdc-field/SKILL.md)
- [Propose Skill Items](../propose-skill-items/SKILL.md)
