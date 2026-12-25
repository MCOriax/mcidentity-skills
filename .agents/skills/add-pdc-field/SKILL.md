---
name: add-pdc-field
description: Add a field to the skill item PDC layout without breaking items that already exist in player inventories. Use when a skill item needs a new stored value.
metadata:
  tags: agents/skill area/skill-items
  related: "skill-item-pdc pdc-tampering"
  updated: "2026-12-25"
---

# Add a PDC Field

Extends the PDC layout as a compatibility-sensitive change, because the format already exists in players' inventories.

## When to Use

- A skill item needs a new stored value.

## Prerequisites

- Keys live in `bukkit/pdc/SkillItemKeys` under the constant namespace `mcidentityskill`, which never changes: `skill_code` and `profession` (required), `display_name`, `skill_skin`, `cooldown_seconds` (optional), and `seal`. Key names are declared in `common/SkillKeys`.
- Item data is untrusted: anyone with NBT access can write it.

## Steps

1. Justify the field. It must describe the item itself. Anything describing a player belongs to the core MCIdentity plugin.
2. Make it optional. Define the fallback used when the key is absent, and make sure the fallback never widens access.
3. Declare the key once in `SkillItemKeys`, with its fixed namespace.
4. Extend `SkillItemCodec` to read and write it, parsing defensively: wrong types and out-of-range values are rejected, not coerced.
5. Add it to `SkillItemSeal#bytes` in `common`, or a client can change it.
6. Extend the model record in `api` (`SkillData`). A component rename breaks other plugins, and the examples under `skills/` that construct it change too.
7. Test the round trip, the absent-key fallback and a malformed value.
8. Document it in `wiki/reference/pdc.md` and `.agents/items/skill-item-pdc.md`.
9. Add it to the files under `skills/` that show `SkillData`.

## Verification

```bash
./gradlew :bukkit:test
```

## Troubleshooting

> [!warning] Never rename or repurpose an existing key
> Never make a new key required for items that already exist.

## Related

- [Create a Skill Item](../create-skill-item/SKILL.md)
