---
name: Plugin Dependencies
description: The plugins MCIdentitySkills depends on at runtime, the minimum versions, and what happens when one is missing.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[mcidentity-integration]]"
source-paths:
  - bukkit/src/main/resources/plugin.yml
  - bukkit/
updated: 2027-01-01
---

# Plugin Dependencies

| Plugin | Declared | Owns | Without it |
|---|---|---|---|
| `MCLibs` | `depend` | The scheduler, chat messages, the agent contract and the central client | The server does not load the plugin. |
| `MCIdentity` | `depend` | The storage worker, the storage settings and the schema retry | The server does not load the plugin; an older version makes it disable itself. |
| `MCIdentityProfessions` | `depend` | The worn profession | The server does not load the plugin. |
| `MythicMobs` | `softdepend` | Every skill behaviour | Warning log; the plugin enables and writes its config, and every cast is refused. |
| `MCAgents` | `softdepend` | AI tools | The `get_my_equipped_skills` and `get_my_skill_cooldowns` tools are not registered. |
| `MCMultiverse`, `MCRealm` | `softdepend` | Nothing used here | Listed only so they enable first when installed. |

## Rules

* The minimum core is **9.0.0**, and the minimum MCIdentityProfessions **0.1.0**. `MCIdentitySkillsLifecycle#coreSupported` looks for a class
  only that version has and the plugin disables itself with one severe message on an older
  core. `PluginLinkingTest` proves the plugin class loads without the core classes, so
  never name a core type in one of its fields or signatures unless that test still passes.
* MythicMobs was made soft in 0.8.1 because a hard `depend` stopped the server loading the
  plugin at all, so no data folder was ever written. `MythicSkillCaster` checks it is
  enabled before every call.
* None of these plugins is bundled or shaded. Do not add another hard dependency without an
  explicit decision from the owner.
