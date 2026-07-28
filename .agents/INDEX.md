---
name: agents-index
description: Sole authority indexing and managing the .agents/ instruction set for the MCIdentitySkill repository.
---

# Agents Index

This file is the primary directory structure and index for all agent
instructions used alongside the MCIdentitySkill repository. It is the sole
authority for the `.agents/` instruction set.

Agents MUST read the root `AGENTS.md`, then the root `INDEX.md`, then this file
before acting. The root `INDEX.md` must NEVER be used to dictate or write files
inside `.agents/`; management of `.agents/` is delegated exclusively here.

These instructions describe **MCIdentitySkill only** — the storage-free,
PDC-based, profession restricted skill add-on. They are not the core MCIdentity
plugin's instructions and must never be merged with them.

## Rules

| File | Purpose |
|---|---|
| [`rules/repository.md`](rules/repository.md) | Rules specific to this repository (no storage, no behaviour, strict restriction). |
| [`rules/directories.md`](rules/directories.md) | Agent directory architecture and strict isolation rules for the `.agents/` tree. |

## Architecture

| File | Purpose |
|---|---|
| [`architecture/pdc_storage.md`](architecture/pdc_storage.md) | The iron rule: skill data lives in the item PDC, never in a database. |
| [`architecture/module_isolation.md`](architecture/module_isolation.md) | `api`/`common` must never import a platform or MythicMobs type. |

## Knowledge

| File | Purpose |
|---|---|
| [`knowledge/skill_item_pdc.md`](knowledge/skill_item_pdc.md) | The PDC key layout of a skill item and its types. |
| [`knowledge/profession_restriction.md`](knowledge/profession_restriction.md) | How the item's profession is matched against the active identity. |
| [`knowledge/mythicmobs_integration.md`](knowledge/mythicmobs_integration.md) | Skill casting through MythicMobs and the boundary around it. |
| [`knowledge/mcidentity_integration.md`](knowledge/mcidentity_integration.md) | Reading the active profession from the core plugin. |
| [`knowledge/folia_threading_model.md`](knowledge/folia_threading_model.md) | Folia regions and the `PlatformScheduler` abstraction. |

## Skills

| File | Purpose |
|---|---|
| [`skills/create_skill_item.md`](skills/create_skill_item.md) | Produce a new profession restricted skill item end to end. |
| [`skills/add_pdc_field.md`](skills/add_pdc_field.md) | Add a field to the item PDC layout compatibly. |
| [`skills/create_platform_implementation.md`](skills/create_platform_implementation.md) | Add support for another server platform. |

## Tools

| File | Purpose |
|---|---|
| [`tools/pdc_key_validator.json`](tools/pdc_key_validator.json) | Validate PDC keys are declared once, namespaced, and documented. |
| [`tools/mythic_skill_linter.json`](tools/mythic_skill_linter.json) | Keep MythicMobs access confined to the bridge and failing softly. |

## Personas

| File | Purpose |
|---|---|
| [`personas/mc_plugin_architect.md`](personas/mc_plugin_architect.md) | Senior cross-platform Minecraft plugin developer persona. |
| [`personas/item_data_specialist.md`](personas/item_data_specialist.md) | Persona owning an item data format already in the wild. |

## Ethics

| File | Purpose |
|---|---|
| [`ethics/safe_degradation.md`](ethics/safe_degradation.md) | Restriction checks fail closed; skill execution fails soft. |

## Git

| File | Purpose |
|---|---|
| [`git/commit_conventions.md`](git/commit_conventions.md) | Conventional commit formatting rules. |
| [`git/branching_strategy.md`](git/branching_strategy.md) | Branch off `master`; tag PDC layout and cross-platform changes. |

## Dependencies

| File | Purpose |
|---|---|
| [`dependencies/hard_dependencies.md`](dependencies/hard_dependencies.md) | MCIdentity and MythicMobs policy. |
| [`dependencies/gradle_multi_project_rules.md`](dependencies/gradle_multi_project_rules.md) | `compileOnly` scoping and shading rules. |
| [`dependencies/java_25_toolchain.md`](dependencies/java_25_toolchain.md) | Java 25 features and the Foojay toolchain. |

## Planning

| File | Purpose |
|---|---|
| [`planning/feature_implementation_steps.md`](planning/feature_implementation_steps.md) | Bottom-up implementation planning template. |

## API

| File | Purpose |
|---|---|
| [`api/skill_provider_contract.md`](api/skill_provider_contract.md) | Design standards for the published contracts. |

## Security

| File | Purpose |
|---|---|
| [`security/pdc_tampering.md`](security/pdc_tampering.md) | Item data is untrusted input authored by players. |
| [`security/dependency_supply_chain.md`](security/dependency_supply_chain.md) | Dependency sourcing and shaded-jar integrity. |
| [`security/secret_management.md`](security/secret_management.md) | Build credentials from the environment only. |

## Performance

| File | Purpose |
|---|---|
| [`performance/async_first_policy.md`](performance/async_first_policy.md) | Never block a game or region thread. |
| [`performance/pdc_read_budget.md`](performance/pdc_read_budget.md) | Read the PDC once per action, never per tick. |

## Compliance

| File | Purpose |
|---|---|
| [`compliance/license_headers.md`](compliance/license_headers.md) | License headers and no source copying between repositories. |

## Deploy

| File | Purpose |
|---|---|
| [`deploy/github_packages_publishing.md`](deploy/github_packages_publishing.md) | Publish the library jars to the GitHub Maven registry. |
| [`deploy/engine_jar_export.md`](deploy/engine_jar_export.md) | Export the shaded universal jar to a test server. |

## Workflows

| File | Purpose |
|---|---|
| [`workflows/ci_pipeline.md`](workflows/ci_pipeline.md) | Build, test, shading, and documentation gates. |

## Prompts

| File | Purpose |
|---|---|
| [`prompts/folia_compatibility_check.md`](prompts/folia_compatibility_check.md) | Region-threading violation review template. |
| [`prompts/skill_item_generator.md`](prompts/skill_item_generator.md) | Few-shot skill item proposal template. |

## Docs

| File | Purpose |
|---|---|
| [`docs/wiki_sync_rules.md`](docs/wiki_sync_rules.md) | Keep `wiki/` in sync with user-facing changes. |
| [`docs/index_maintenance.md`](docs/index_maintenance.md) | Keep `INDEX.md` current with root structure changes. |
