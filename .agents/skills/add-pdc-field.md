---
name: Add a PDC Field
description: Steps for adding a new field to the skill item persistent data container layout.
---

# Skill: Add a PDC Field

Adding a field changes a data format that already exists in players'
inventories. Treat it as a compatibility-sensitive change.

## Steps

1. **Justify it.** The field must describe the item itself. Anything describing
   a player belongs to the core MCIdentity plugin, not here.
2. **Make it optional.** Items written by earlier versions will not carry it.
   Define the fallback used when the key is absent, and make sure that fallback
   never widens access.
3. **Declare the key once** in the shared key holder, namespaced to this plugin.
4. **Extend the codec** to read and write it, parsing defensively — wrong types
   and out-of-range values are rejected, not coerced silently.
5. **Extend the model record** in `api`, remembering that a component rename
   breaks integrators.
6. **Test** the round trip, the absent-key fallback, and a malformed value.
7. **Document** it in `wiki/pdc.md` and
   [`../knowledge/skill-item-pdc.md`](../knowledge/skill-item-pdc.md), then bump
   the version and tag the pull request as a PDC layout change.

## Never

* Rename or repurpose an existing key.
* Make a new key required for items that already exist.
