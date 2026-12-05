---
name: Plugin Dependencies
description: The plugins MCIdentitySkill depends on at runtime, the minimum MCIdentity version, and what happens when one is missing.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[mcidentity-integration]]"
source-paths:
  - platforms/engine/src/main/resources/plugin.yml
  - bukkit/
updated: 2026-12-05
---

# Plugin Dependencies

| Plugin | Declared | Owns | Without it |
|---|---|---|---|
| `MCIdentity` | `depend` | The worn profession and the shared scheduler types | Severe log; the plugin disables itself. |
| `MythicMobs` | `softdepend` | Every skill behaviour | Warning log; the plugin enables and writes its config, and every cast is refused. |
| `MCAgents` | `softdepend` | AI tools | The `get_my_equipped_skills` and `get_my_skill_cooldowns` tools are not registered. |
| `MCMultiverse`, `MCRealm` | `softdepend` | Nothing used here | Listed only so they enable first when installed. |

## Rules

* `HardDependencies` runs the checks at enable time. MCIdentity missing never degrades into
  "allow everything".
* The minimum core is **5.0.0** (`MINIMUM_CORE_VERSION` in `AbstractMCIdentitySkillPlugin`):
  the plugin probes the core's `PlatformScheduler` and profession-wearing classes and
  disables itself with a severe message on an older core, rather than failing with a
  class-loading error.
* MythicMobs was made soft in 0.8.1 because a hard `depend` stopped the server loading the
  plugin at all, so no data folder was ever written. `MythicSkillCaster` checks it is
  enabled before every call.
* The `central` database type uses the core's `CentralHttpClient`; without it the backend
  refuses with a clear message.
* None of these plugins is bundled or shaded. Do not add another hard dependency without an
  explicit decision from the owner.
