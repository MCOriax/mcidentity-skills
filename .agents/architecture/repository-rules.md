---
name: Repository Rules
description: The rules that hold for every change in MCIdentitySkills and the file that owns each one.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[repository-map]]"
source-paths:
  - gradle.properties
updated: 2026-12-23
---

# Repository Rules

Orientation is in [[repository-map]].

| Rule | Owner |
|---|---|
| A skill's definition lives in the item PDC; the database holds only equipped slots. | [[pdc-storage]] |
| An equipped skill is permanent and held once; the rules live in `SkillEquipService`. | [[equipped-skills]] |
| MythicMobs implements every skill effect; this plugin only decides who may cast. | [[mythicmobs-integration]] |
| A skill item is usable only while the worn profession matches exactly; deny on doubt. | [[profession-restriction]] |
| Keep `api`, `common` and `tools` pure Java. | [[module-isolation]] |
| Never block a game or region thread; schedule through the MCLibs `PlatformScheduler`. | [[folia-threading-model]] |
| Treat every PDC value as untrusted input. | [[pdc-tampering]] |
| Use MCLibs and the MCIdentity libraries for shared code; never copy or shade it. | [[0006-shared-code-from-mclibs]] |
| Update the wiki page that describes a change in the same commit. | [[documentation-placement]] |

## Conventions

* Package root `io.github.mcoriax.mcidentityskills`, then the module name.
* Always the committed Gradle wrapper, never a system `gradle`.
* The plugin is named `MCIdentitySkills`; the repository and the published artifacts are
  `mcidentity-skills`. The Java packages, the item key namespace and the storage names keep
  `mcidentityskill`.
* `project-version` in `gradle.properties` is the only version carrier; never change it
  without the owner's approval.
* `build/`, `**/build/` and `.gradle/` are generated and git-ignored; the exported jar is a
  build product, never committed.
