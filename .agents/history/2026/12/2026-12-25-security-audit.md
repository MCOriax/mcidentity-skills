---
name: Security Audit
description: Fixes from a security audit - sealed skill items, safe item reading, one equip per slot and skill in every storage, database TLS, and casts in the air.
tags:
  - agents/history
date: 2026-12-25
---

# Security Audit

- A creative client could write any skill item. `SkillItemSeal` now seals every item with HMAC-SHA-256, and `SkillItemCodec` refuses an item without a valid seal. `SkillItemKeySource` finds the key: `skill_items.key`, `MCIDENTITY_SKILLS_ITEM_KEY`, or the generated `item.key`.
- Stored items were read with unfiltered Java deserialization. `StoredSkillItem` uses `StoredItems` of MCLibs; `ItemStackSerializer` is gone. Older stored items cannot be read.
- Two servers could fill one slot or store one skill twice. `identity_equipped_skills` has `skill_code` with a unique key, MongoDB checks the code in the same update, and the central request sends `expect_empty` and `skill_code`. `IMCIdentitySkillDB#equipSkill` takes the code and answers an `EquipResult`.
- An equip whose answer was lost gave the item back although it was stored. The slot is read again first; `EquipResult.STORAGE_UNCLEAR` is new.
- An item given to a dead player was lost on respawn. `PlayerItems` drops it on the ground.
- A right click in the air never cast a skill, because Bukkit reports it as cancelled. `SkillUseListener` now reads the result of the item.
- A reconnect ended every cooldown. Only finished cooldowns are forgotten on quit.
- MySQL ran without TLS, and no database call had a time limit. The addresses come from MCLibs, with the new key `ssl`; MongoDB has a 30 second read limit.
- Compiles against MCLibs 0.8.0, which a server now needs. It signs central requests with an issued key and refuses `http` to another machine.
- The MCLibs libraries are named `mclibs-*` from 0.8.0 on, because the owner renames the repository to `mclibs`.
