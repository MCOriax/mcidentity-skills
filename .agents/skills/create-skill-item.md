---
name: Create a Skill Item
description: Steps for producing a new profession restricted skill item end to end.
---

# Skill: Create a Skill Item

Produces an item that casts a MythicMobs skill and is restricted to one
profession.

## Steps

1. **Confirm the MythicMobs skill exists.** The `skill_code` must match a skill
   ID MythicMobs can resolve. A skill item pointing at a missing ID is denied at
   cast time, not at creation.
2. **Confirm the profession exists.** The `profession` must match a system code
   MCIdentity has registered, spelled exactly as in its profession YAML.
3. **Build the item.** Set the material, display name, and any model data, then
   write the PDC keys through the shared key holder — never with string
   literals. `skill_code` and `profession` are both mandatory.
4. **Verify the round trip.** Read the item back through the codec and assert
   the parsed model equals what was written.
5. **Verify the restriction.** With a matching active profession the item
   equips and casts; with any other profession both are denied with a message
   naming the required profession.

## Do not

* Record the item anywhere outside the item itself.
* Add a per-item config entry, registry, or lookup table.
* Grant access when the profession key is missing.
