---
name: Agent Entry File
description: Entry point for AI agents working in mcidentity-skill. Summarizes the repository and links to detailed docs, skills, current state, and history.
tags:
  - agents/entry
updated: 2026-12-05
---

# Agent Entry File

> [!info] Audience
> This file and everything under `.agents/` are written for AI agents working in this repository. Human-facing documentation lives in `README.md` and `wiki/`.

`mcidentity-skill` builds MCIdentitySkill, an add-on to the MCIdentity core plugin. It ships profession-restricted skill items that cast MythicMobs skills, and ten permanent equip slots per player, on SpigotMC, PaperMC and Folia from one universal jar.

## Tech Stack

- Java 25 toolchain, Gradle multi-project with the committed wrapper (`gradlew`, `settings.gradle`)
- Shared build logic from `io.github.mcengine.build-logic` and Shadow 9.6.1 (`build.gradle`)
- Storage: SQLite (default), MySQL, PostgreSQL, MongoDB and the central server
- Version 0.9.1 in `project-version` of `gradle.properties`, group `io.github.mcoriax`

## Repository Map

| Path | Purpose |
|------|---------|
| `api/` | Pure Java contracts and models. Published. |
| `common/` | Profession matching, access policy, storage backends, central client. Published. |
| `tools/` | MCAgents AI tools, bound reflectively. Bundled, not published. |
| `bukkit/` | Shared plugin core: lifecycle, commands, GUI, PDC codec, bridges, scheduling. Published. |
| `platforms/spigotmc/`, `platforms/papermc/`, `platforms/foliamc/` | Thin entry points. |
| `platforms/engine/` | Universal entry point and the only distributed jar. |
| `.github/workflows/` | `publish.yml` and `release.yml`. |
| `wiki/` | Human documentation and release logs. |

## Key Boundaries

- A skill's definition lives in the item PDC; the database holds only equipped slots keyed by player UUID. See [Storage Boundary](.agents/architecture/pdc-storage.md).
- A skill item is usable only while the worn profession matches exactly; deny on doubt. See [Profession Restriction](.agents/access/profession-restriction.md).
- `api`, `common` and `tools` never import a platform type. See [Module Isolation](.agents/architecture/module-isolation.md).
- Nothing blocks a game or region thread. See [Threading and Async Work](.agents/threading/folia-threading-model.md).
- Never change `project-version` without the owner's approval. See [Repository Rules](.agents/architecture/repository-rules.md).

## External Integrations

- MCIdentity core, hard dependency (5.0.0 or newer): [MCIdentity Integration](.agents/integrations/mcidentity-integration.md).
- MythicMobs, soft dependency that owns every skill effect: [MythicMobs Integration](.agents/integrations/mythicmobs-integration.md).
- MCAgents and the other soft dependencies: [Plugin Dependencies](.agents/integrations/hard-dependencies.md).

## Documentation

### Architecture and API

- [Repository Map](.agents/architecture/repository-map.md): classes, entry points, tests
- [Repository Rules](.agents/architecture/repository-rules.md): standing rules and conventions
- [Module Isolation](.agents/architecture/module-isolation.md): pure Java layers
- [Safe Degradation](.agents/architecture/safe-degradation.md): fail-closed and fail-soft behaviour
- [Storage Boundary](.agents/architecture/pdc-storage.md): what lives in the item and what in the database
- [Skill Provider Contract](.agents/api/skill-provider-contract.md): the published `api` surface

### Items, Access and Storage

- [Skill Item PDC Layout](.agents/items/skill-item-pdc.md): keys and types
- [PDC Read Budget](.agents/items/pdc-read-budget.md): read once per action
- [PDC Tampering](.agents/items/pdc-tampering.md): untrusted item data
- [Profession Restriction](.agents/access/profession-restriction.md): matching and denial cases
- [Equipped Skills](.agents/access/equipped-skills.md): slots and equip rules
- [Storage Backends](.agents/storage/storage-backends.md): database types and rules

### Integrations and Threading

- [MCIdentity Integration](.agents/integrations/mcidentity-integration.md): the worn-profession lookup
- [MythicMobs Integration](.agents/integrations/mythicmobs-integration.md): casting boundary
- [Plugin Dependencies](.agents/integrations/hard-dependencies.md): declared dependencies
- [Threading and Async Work](.agents/threading/folia-threading-model.md): scheduler abstraction

### Build, CI, Security and Wiki

- [Gradle Build Rules](.agents/build/gradle-multi-project-rules.md): modules, scoping, shading
- [Engine Jar Export](.agents/build/engine-jar-export.md): the distributed jar
- [Verification Gates](.agents/ci/ci-pipeline.md): workflows and local gates
- [Secret Management](.agents/security/secret-management.md): credentials
- [Documentation Placement](.agents/wiki/documentation-placement.md): which wiki page to update

## Skills

- [Build and Test MCIdentitySkill](.agents/skills/build/build-and-test.md): build, test, jar
- [Implement a Feature](.agents/skills/features/feature-implementation-steps.md): layer by layer
- [Create a Platform Implementation](.agents/skills/platforms/create-platform-implementation.md): new platform module
- [Add a PDC Field](.agents/skills/skill-items/add-pdc-field.md): extend the item layout
- [Create a Skill Item](.agents/skills/skill-items/create-skill-item.md): build a restricted item
- [Propose Skill Items](.agents/skills/skill-items/propose-skill-items.md): draft definitions
- [Publish a Release](.agents/skills/release/publish-release.md): release branch and publishing
- [Maintain Agent Docs](.agents/skills/agent-docs/maintain-agent-docs.md): keep these docs current

## State and History

- [Project Status](.agents/state/project-status.md): current state of the repository
- [Open Work](.agents/state/open-work.md): in-progress and planned work
- [Known Issues](.agents/state/known-issues.md): known bugs and limitations
- [History Index](.agents/history/history-index.md): chronological record of changes
- [Decisions Index](.agents/decisions/decisions-index.md): significant technical decisions

## Working Rules

- Before starting a task, read Project Status and Open Work.
- After changing the repository, update the affected `.agents/` files and add a history entry, as described in [Maintain Agent Docs](.agents/skills/agent-docs/maintain-agent-docs.md).
