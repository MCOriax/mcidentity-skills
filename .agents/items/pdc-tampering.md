---
name: PDC Tampering
description: Treating item persistent data as untrusted input that a player may have crafted.
tags:
  - agents/domain
  - area/items
related:
  - "[[skill-item-pdc]]"
source-paths:
  - bukkit/
updated: 2026-12-25
---

# PDC Tampering

Item data can be authored by anyone with NBT access — a creative-mode player, a
permissive item editor plugin, or an imported schematic. Treat every PDC value
as untrusted input.

## Rules

* **Only a sealed item counts.** `SkillItemCodec` writes and checks a `SkillItemSeal`
  (HMAC-SHA-256 over every value). Never build a `SkillData` from an item another way.
* **Validate before use.** Reject values that are blank, over-long, or of the
  wrong type. A malformed skill item is denied, never partially honoured.
* **Never interpolate into a command.** A `skill_code` must never be pasted into
  a console command string, a permission node, or a config path. Pass it to the
  MythicMobs API as a parameter only.
* **Never trust a profession claim to grant.** The item's profession is matched
  against MCIdentityProfessions' authoritative session value; the item can only narrow
  access, never widen it.
* **Bound numeric fields.** Cooldowns and similar numbers are clamped to a sane
  range rather than used raw.
* **Do not echo raw values into chat.** Sanitize before showing an item's stored
  strings to a player, so a crafted value cannot inject colour codes or
  formatting into someone else's screen.
