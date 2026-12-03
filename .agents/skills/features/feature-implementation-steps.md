---
name: Feature Implementation Steps
description: The bottom-up order for implementing an MCIdentitySkill feature across api, common, bukkit and the platform modules.
---

# Feature Implementation Steps

Work bottom-up so each layer is testable before the next depends on it.

1. **Contract (`api`).** Add or extend the model or interface. No Bukkit, Folia or
   MythicMobs imports.
2. **Logic (`common`).** Implement the decision in pure Java and unit test it. Profession
   matching and access decisions always land here (`ProfessionMatcher`,
   `DefaultSkillAccessPolicy`).
3. **PDC (`bukkit/pdc`).** If the feature adds an item field, follow
   [`add-pdc-field.md`](../skill-items/add-pdc-field.md).
4. **Platform wiring (`bukkit`).** Listeners, commands, events and the MythicMobs bridge,
   following [`../knowledge/folia-threading-model.md`](../../knowledge/folia-threading-model.md).
5. **Entry points (`platforms:*`).** Only if the feature needs new registration or a new
   `plugin.yml` entry.
6. **Docs.** Update the page named in
   [`../rules/documentation-placement.md`](../../rules/documentation-placement.md) and the
   index for any agent file added or removed, in the same commit.

Before starting, check where the data belongs
([`../architecture/pdc-storage.md`](../../architecture/pdc-storage.md)) and whether the
behaviour belongs in a MythicMobs skill definition instead.
