---
name: Agent Entry File
description: Summary of the MCIdentitySkill repository and the links to its detailed agent files.
---

# MCIdentitySkill

MCIdentitySkill is an add-on to the core MCIdentity plugin. It ships profession-restricted
skill items that cast MythicMobs skills, and ten permanent equip slots per player, on
SpigotMC, PaperMC and Folia from one universal jar. It is a Java 25 Gradle multi-project.
Branching, commits, pull requests and the plan workflow follow the owner's shared
conventions and are not restated in this repository.

## Modules

| Module | Role |
|---|---|
| `api` | Pure-Java contracts and models. Published. |
| `common` | Profession matching, access policy, storage backends, central client. Published. |
| `tools` | MCAgents AI tools, bound reflectively. Bundled, not published. |
| `bukkit` | Shared plugin core: lifecycle, commands, GUI, PDC codec, MythicMobs and MCIdentity bridges, scheduling. Published. |
| `platforms:spigotmc`, `papermc`, `foliamc` | Thin entry points. |
| `platforms:engine` | The universal jar. |

## Key boundaries

* A skill's definition lives in the item's PDC; the database holds only equipped slots,
  keyed by the player UUID.
* MCIdentity 5.0.0 or newer is a hard dependency; MythicMobs is soft and owns every skill
  effect.
* `api`, `common` and `tools` never import a platform type; nothing blocks a game thread.

## Where to read next

| Need | File |
|---|---|
| Every index | [`.agents/index/root-index.md`](.agents/index/root-index.md) |
| Modules, classes, commands, tests | [`.agents/wiki/context/repository-map.md`](.agents/wiki/context/repository-map.md) |
| Rules for any change | [`.agents/rules/repository.md`](.agents/rules/repository.md) |
| What is stored where | [`.agents/architecture/pdc-storage.md`](.agents/architecture/pdc-storage.md) |
| Skill item PDC layout | [`.agents/knowledge/skill-item-pdc.md`](.agents/knowledge/skill-item-pdc.md) |
| Equip rules and menu | [`.agents/knowledge/equipped-skills.md`](.agents/knowledge/equipped-skills.md) |
| Profession restriction | [`.agents/knowledge/profession-restriction.md`](.agents/knowledge/profession-restriction.md) |
| Threading on Folia | [`.agents/knowledge/folia-threading-model.md`](.agents/knowledge/folia-threading-model.md) |
| Build wiring and shading | [`.agents/dependencies/gradle-multi-project-rules.md`](.agents/dependencies/gradle-multi-project-rules.md) |
| Prior work and decisions | [`.agents/index/memory-index.md`](.agents/index/memory-index.md) |
