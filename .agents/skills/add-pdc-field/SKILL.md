---
name: add-pdc-field
description: Add a field to the skill item PDC layout without breaking items that already exist in player inventories. Use when a skill item needs a new stored value.
metadata:
  tags: agents/skill area/skill-items
  related: "skill-item-pdc pdc-tampering"
  updated: "2026-12-14"
---

# Add a PDC Field

Extends the PDC layout as a compatibility-sensitive change, because the format already exists in players' inventories.

## When to Use

- A skill item needs a new stored value.

## Prerequisites

- Read [[skill-item-pdc]] and [[pdc-tampering]].

## Steps

1. Justify the field. It must describe the item itself. Anything describing a player belongs to the core MCIdentity plugin.
2. Make it optional. Define the fallback used when the key is absent, and make sure the fallback never widens access.
3. Declare the key once in `SkillItemKeys`, namespaced to this plugin.
4. Extend `SkillItemCodec` to read and write it, parsing defensively: wrong types and out-of-range values are rejected, not coerced.
5. Extend the model record in `api` (`SkillData`). A component rename breaks integrators ([[skill-provider-contract]]).
6. Test the round trip, the absent-key fallback and a malformed value.
7. Document it in `wiki/reference/pdc.md` and [[skill-item-pdc]].

## Verification

```bash
./gradlew :bukkit:test
```

## Troubleshooting

> [!warning] Never rename or repurpose an existing key
> Never make a new key required for items that already exist.

## Related

- [Create a Skill Item](../create-skill-item/SKILL.md)
