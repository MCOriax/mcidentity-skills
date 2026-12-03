---
name: Repository Rules
description: The rules that hold for every change in MCIdentitySkill and the file that owns each one.
---

# Repository Rules

Orientation is in [`../wiki/context/repository-map.md`](../wiki/context/repository-map.md).

| Rule | Owner |
|---|---|
| A skill's definition lives in the item PDC; the database holds only equipped slots. | [`../architecture/pdc-storage.md`](../architecture/pdc-storage.md) |
| An equipped skill is permanent and held once; the rules live in `SkillEquipService`. | [`../knowledge/equipped-skills.md`](../knowledge/equipped-skills.md) |
| MythicMobs implements every skill effect; this plugin only decides who may cast. | [`../knowledge/mythicmobs-integration.md`](../knowledge/mythicmobs-integration.md) |
| A skill item is usable only while the worn profession matches exactly; deny on doubt. | [`../knowledge/profession-restriction.md`](../knowledge/profession-restriction.md) |
| Keep `api`, `common` and `tools` pure Java. | [`../architecture/module-isolation.md`](../architecture/module-isolation.md) |
| Never block a game or region thread; schedule through `Schedulers`. | [`../knowledge/folia-threading-model.md`](../knowledge/folia-threading-model.md) |
| Treat every PDC value as untrusted input. | [`../security/pdc-tampering.md`](../security/pdc-tampering.md) |
| Update the wiki page that describes a change in the same commit. | [`documentation-placement.md`](documentation-placement.md) |

## Conventions

* Package root `io.github.mcoriax.mcidentityskill`, then the module name.
* Always the committed Gradle wrapper, never a system `gradle`.
* `project-version` in `gradle.properties` is the only version carrier; never change it
  without the owner's approval. `mcidentity-core-version` beside it is the core version
  compiled against.
* `build/`, `**/build/` and `.gradle/` are generated and git-ignored; the exported jar is a
  build product, never committed.
