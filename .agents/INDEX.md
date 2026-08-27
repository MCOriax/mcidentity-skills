---
name: agents-index
description: Index of .agents/ — the sole authority for the MCIdentitySkill agent instruction set.
---

# Agents Index

**Scope:** `.agents/`
**Parent:** [root-index](../INDEX.md)

This index is the sole authority that indexes and manages `.agents/`. Nothing
outside `.agents/` may dictate or write files inside this tree. Any file added to
or removed from `.agents/` is reflected here in the same commit.

## Rules

| File | Purpose |
|---|---|
| [`rules/repository.md`](rules/repository.md) | Rules specific to this repository (no storage, no behaviour, strict restriction). |
| [`rules/directories.md`](rules/directories.md) | Placement authority for `.agents/` and `wiki/`, including creating a new folder. |
| [`rules/versioning.md`](rules/versioning.md) | Never change the project version without explicit user approval. |

## Git

| File | Purpose |
|---|---|
| [`git/commit-conventions.md`](git/commit-conventions.md) | Conventional commit formatting rules. |
| [`git/branching-strategy.md`](git/branching-strategy.md) | Branch naming, stacking order, PDC layout and cross-platform change tags. |
| [`git/pull-request-template.md`](git/pull-request-template.md) | Human-readable PR titles and the required body sections. |

## Planning

| File | Purpose |
|---|---|
| [`planning/task-workflow.md`](planning/task-workflow.md) | Intake, task decomposition, stacked branches, in-order merging. |
| [`planning/feature-implementation-steps.md`](planning/feature-implementation-steps.md) | Bottom-up implementation planning template. |

## Memory

| File | Purpose |
|---|---|
| [`memory/tasks/system-code-constant.md`](memory/tasks/system-code-constant.md) | Task record for the `system_code` constant fix and the duplicate instruction cleanup. |

## Prompts

| File | Purpose |
|---|---|
| [`prompts/branch-and-commit.md`](prompts/branch-and-commit.md) | Standing prompt applying the branch and commit convention to every task. |
| [`prompts/folia-compatibility-check.md`](prompts/folia-compatibility-check.md) | Region-threading violation review template. |
| [`prompts/skill-item-generator.md`](prompts/skill-item-generator.md) | Few-shot skill item proposal template. |

## Creators

| File | Purpose |
|---|---|
| [`creators/instruction-creator.md`](creators/instruction-creator.md) | Creates and maintains instruction files under `.agents/`. |
| [`creators/information-creator.md`](creators/information-creator.md) | Creates and maintains documentation pages under `wiki/`. |
| [`creators/changelog-creator.md`](creators/changelog-creator.md) | Creates and maintains versioned logs under `wiki/logs/`. |
| [`creators/index-creator.md`](creators/index-creator.md) | Owns the template, split threshold, and audit for every `INDEX.md`. |

## Architecture

| File | Purpose |
|---|---|
| [`architecture/pdc-storage.md`](architecture/pdc-storage.md) | The iron rule: skill data lives in the item PDC, never in a database. |
| [`architecture/module-isolation.md`](architecture/module-isolation.md) | `api`/`common` must never import a platform or MythicMobs type. |

## Knowledge

| File | Purpose |
|---|---|
| [`knowledge/skill-item-pdc.md`](knowledge/skill-item-pdc.md) | The PDC key layout of a skill item and its types. |
| [`knowledge/profession-restriction.md`](knowledge/profession-restriction.md) | How the item's profession is matched against the active identity. |
| [`knowledge/mythicmobs-integration.md`](knowledge/mythicmobs-integration.md) | Skill casting through MythicMobs and the boundary around it. |
| [`knowledge/mcidentity-integration.md`](knowledge/mcidentity-integration.md) | Reading the active profession from the core plugin. |
| [`knowledge/folia-threading-model.md`](knowledge/folia-threading-model.md) | Folia regions and the `PlatformScheduler` abstraction. |

## Skills

| File | Purpose |
|---|---|
| [`skills/create-skill-item.md`](skills/create-skill-item.md) | Produce a new profession restricted skill item end to end. |
| [`skills/add-pdc-field.md`](skills/add-pdc-field.md) | Add a field to the item PDC layout compatibly. |
| [`skills/create-platform-implementation.md`](skills/create-platform-implementation.md) | Add support for another server platform. |

## API

| File | Purpose |
|---|---|
| [`api/skill-provider-contract.md`](api/skill-provider-contract.md) | Design standards for the published contracts. |

## Security

| File | Purpose |
|---|---|
| [`security/pdc-tampering.md`](security/pdc-tampering.md) | Item data is untrusted input authored by players. |
| [`security/dependency-supply-chain.md`](security/dependency-supply-chain.md) | Dependency sourcing and shaded-jar integrity. |
| [`security/secret-management.md`](security/secret-management.md) | Build credentials from the environment only. |

## Performance

| File | Purpose |
|---|---|
| [`performance/async-first-policy.md`](performance/async-first-policy.md) | Never block a game or region thread. |
| [`performance/pdc-read-budget.md`](performance/pdc-read-budget.md) | Read the PDC once per action, never per tick. |

## Dependencies

| File | Purpose |
|---|---|
| [`dependencies/hard-dependencies.md`](dependencies/hard-dependencies.md) | MCIdentity and MythicMobs policy. |
| [`dependencies/gradle-multi-project-rules.md`](dependencies/gradle-multi-project-rules.md) | `compileOnly` scoping and shading rules. |
| [`dependencies/java-25-toolchain.md`](dependencies/java-25-toolchain.md) | Java 25 features and the Foojay toolchain. |

## Deploy

| File | Purpose |
|---|---|
| [`deploy/github-packages-publishing.md`](deploy/github-packages-publishing.md) | Publish the library jars to the GitHub Maven registry. |
| [`deploy/engine-jar-export.md`](deploy/engine-jar-export.md) | Export the shaded universal jar to a test server. |

## Workflows

| File | Purpose |
|---|---|
| [`workflows/ci-pipeline.md`](workflows/ci-pipeline.md) | Build, test, shading, and documentation gates. |

## Docs

| File | Purpose |
|---|---|
| [`docs/wiki-sync-rules.md`](docs/wiki-sync-rules.md) | Keep `wiki/` in sync with user-facing changes. |
| [`docs/index-maintenance.md`](docs/index-maintenance.md) | Keep every index current with structural changes. |

## Personas

| File | Purpose |
|---|---|
| [`personas/mc-plugin-architect.md`](personas/mc-plugin-architect.md) | Senior cross-platform Minecraft plugin developer persona. |
| [`personas/item-data-specialist.md`](personas/item-data-specialist.md) | Persona owning an item data format already in the wild. |

## Ethics

| File | Purpose |
|---|---|
| [`ethics/safe-degradation.md`](ethics/safe-degradation.md) | Restriction checks fail closed; skill execution fails soft. |

## Compliance

| File | Purpose |
|---|---|
| [`compliance/license-headers.md`](compliance/license-headers.md) | License headers and no source copying between repositories. |

## Tools

| File | Purpose |
|---|---|
| [`tools/pdc-key-validator.json`](tools/pdc-key-validator.json) | Validate PDC keys are declared once, namespaced, and documented. |
| [`tools/mythic-skill-linter.json`](tools/mythic-skill-linter.json) | Keep MythicMobs access confined to the bridge and failing softly. |
