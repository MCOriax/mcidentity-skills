---
name: Agents Index
description: Index of MCIdentitySkill's local rules, architecture, knowledge, procedures and tool specs under .agents/.
---

# Agents Index

**Scope:** `.agents/` rule and knowledge folders
**Parent:** [`root-index.md`](root-index.md)

## Rules

| File | Purpose |
|---|---|
| [`../rules/repository.md`](../rules/repository.md) | The rules for every change, each linked to its owning file, plus repository conventions. |
| [`../rules/documentation-placement.md`](../rules/documentation-placement.md) | Which wiki page covers which surface, and where config keys live. |

## Architecture

| File | Purpose |
|---|---|
| [`../architecture/pdc-storage.md`](../architecture/pdc-storage.md) | Skill definitions live in the item PDC; the database holds equipped slots. |
| [`../architecture/storage-backends.md`](../architecture/storage-backends.md) | The backends behind `IMCIdentitySkillDB`, selection and failure semantics. |
| [`../architecture/module-isolation.md`](../architecture/module-isolation.md) | `api`, `common` and `tools` never import a platform or MythicMobs type. |

## Knowledge

| File | Purpose |
|---|---|
| [`../knowledge/skill-item-pdc.md`](../knowledge/skill-item-pdc.md) | The PDC key layout of a skill item and its types. |
| [`../knowledge/equipped-skills.md`](../knowledge/equipped-skills.md) | The ten slots, permanence and no-duplicate rules, and the menu layout. |
| [`../knowledge/profession-restriction.md`](../knowledge/profession-restriction.md) | How the item's profession is matched against the worn profession. |
| [`../knowledge/mythicmobs-integration.md`](../knowledge/mythicmobs-integration.md) | Skill casting through MythicMobs and the boundary around it. |
| [`../knowledge/mcidentity-integration.md`](../knowledge/mcidentity-integration.md) | Reading the worn profession from the core plugin and the core artifacts compiled against. |
| [`../knowledge/folia-threading-model.md`](../knowledge/folia-threading-model.md) | Never blocking, the `Schedulers` registry, and a Folia review checklist. |

## Skills

| File | Purpose |
|---|---|
| [`../skills/features/feature-implementation-steps.md`](../skills/features/feature-implementation-steps.md) | Bottom-up order for a feature across the modules. |
| [`../skills/skill-items/create-skill-item.md`](../skills/skill-items/create-skill-item.md) | Produce a new profession-restricted skill item end to end. |
| [`../skills/skill-items/add-pdc-field.md`](../skills/skill-items/add-pdc-field.md) | Add a field to the item PDC layout compatibly. |
| [`../skills/platforms/create-platform-implementation.md`](../skills/platforms/create-platform-implementation.md) | Add support for another server platform. |

## Prompts

| File | Purpose |
|---|---|
| [`../prompts/skill-item-generator.md`](../prompts/skill-item-generator.md) | Few-shot template for proposing skill items for a profession. |

## API

| File | Purpose |
|---|---|
| [`../api/skill-provider-contract.md`](../api/skill-provider-contract.md) | Design standards for the published contracts. |

## Security

| File | Purpose |
|---|---|
| [`../security/pdc-tampering.md`](../security/pdc-tampering.md) | Item data is untrusted input authored by players. |
| [`../security/secret-management.md`](../security/secret-management.md) | Credentials from config and environment only, never logged. |

## Performance

| File | Purpose |
|---|---|
| [`../performance/pdc-read-budget.md`](../performance/pdc-read-budget.md) | Read the PDC once per action, never per tick. |

## Dependencies

| File | Purpose |
|---|---|
| [`../dependencies/hard-dependencies.md`](../dependencies/hard-dependencies.md) | MCIdentity as the hard dependency, its minimum version, and the soft dependencies. |
| [`../dependencies/gradle-multi-project-rules.md`](../dependencies/gradle-multi-project-rules.md) | Modules, build logic, repositories, scopes and shading. |

## Deploy

| File | Purpose |
|---|---|
| [`../deploy/github-packages-publishing.md`](../deploy/github-packages-publishing.md) | The published libraries, their coordinates, and the publish workflow. |
| [`../deploy/engine-jar-export.md`](../deploy/engine-jar-export.md) | Export the universal jar to a test server and check it. |

## Workflows

| File | Purpose |
|---|---|
| [`../workflows/ci-pipeline.md`](../workflows/ci-pipeline.md) | Local verification gates and what the GitHub workflows run. |

## Ethics

| File | Purpose |
|---|---|
| [`../ethics/safe-degradation.md`](../ethics/safe-degradation.md) | Restriction checks fail closed; casts and storage fail soft. |

## Tools

| File | Purpose |
|---|---|
| [`../tools/pdc-key-validator.json`](../tools/pdc-key-validator.json) | Validate PDC keys are declared once, namespaced and documented. |
| [`../tools/mythic-skill-linter.json`](../tools/mythic-skill-linter.json) | Keep MythicMobs access confined to the bridge and failing softly. |
