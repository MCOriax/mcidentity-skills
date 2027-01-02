---
name: Agent Entry File
description: Entry point for AI agents working in mcidentity-skills. Summarizes the repository and links to detailed docs, skills, current state, and history.
tags:
  - agents/entry
updated: 2026-12-24
---

# Agent Entry File

> [!info] Audience
> This file and everything under `.agents/` are written for AI agents working in this repository. Human-facing documentation lives in `README.md` and `wiki/`.

`mcidentity-skills` builds MCIdentitySkills, an add-on to MCIdentityProfessions and the MCIdentity core. It ships profession-restricted skill items that cast MythicMobs skills, and ten permanent equip slots per player, on SpigotMC, PaperMC and Folia from one universal jar.

## Tech Stack

- Java 25 toolchain, Gradle multi-project with the committed wrapper (`gradlew`, `settings.gradle`)
- Shared build logic from `io.github.mcengine.build-logic` 0.6.0 (`build.gradle`), which also builds the shaded jar
- Storage: SQLite (default), MySQL, PostgreSQL, MongoDB and the central server
- Version 0.22.0 in `project-version` of `gradle.properties`, group `io.github.mcoriax`

## Repository Map

| Path | Purpose |
|------|---------|
| `api/` | Pure Java contracts and models. Published. |
| `common/` | `MCIdentitySkillsProvider` (the one API file), custom skills, cooldowns, profession matching, access policy, storage backends, central client. Published. |
| `tools/` | MCAgents AI tools on the MCLibs agent contract. Bundled, not published. |
| `bukkit/` | The plugin on every server: plugin class, commands, GUI, PDC codec, MythicMobs bridge. Published. Holds `plugin.yml` and the setting defaults (`DefaultSettings`), and builds the server jar. |
| `skills/` | Published skills for developers of other plugins, one job each. |
| `.github/workflows/` | `publish.yml` and `release.yml`. |
| `wiki/` | Human documentation and release logs. |

## Key Boundaries

- `common/.../MCIdentitySkillsProvider` is the whole API: each function has at most one guard and one call. Logic lives in the class it calls. See [Decision 0008](.agents/decisions/0008-one-api-file.md).
- `MCIdentitySkillsPlugin` holds only what the server calls and hands it to `MCIdentitySkillsLifecycle`. Put API in `MCIdentitySkillsProvider`, never in the plugin class.
- A skill's definition lives in the item PDC; the database holds only equipped slots keyed by player UUID. See [Storage Boundary](.agents/architecture/pdc-storage.md).
- A skill item is usable only while the worn profession matches exactly; deny on doubt. See [Profession Restriction](.agents/access/profession-restriction.md).
- `api`, `common` and `tools` never import a platform type. See [Module Isolation](.agents/architecture/module-isolation.md).
- Nothing blocks a game or region thread. See [Threading and Async Work](.agents/threading/folia-threading-model.md).
- Never change `project-version` without the owner's approval. See [Repository Rules](.agents/architecture/repository-rules.md).
- Every change is written to the log of MCLibs: `SkillLogEntries` says what a call of `IMCIdentitySkillDB` changed. Give a new storage function that changes something a case there, with a test, and never log a secret, chat text, a place or an item.

## External Integrations

- MCLibs, hard dependency: shared code, never copied or shaded. See [Decision 0006](.agents/decisions/0006-shared-code-from-mclibs.md).
- MCIdentityProfessions (0.1.0 or newer) and the MCIdentity core (9.0.0 or newer), hard dependencies: [MCIdentity Integration](.agents/integrations/mcidentity-integration.md).
- MythicMobs, soft dependency that owns every skill effect except custom skills other plugins register: [MythicMobs Integration](.agents/integrations/mythicmobs-integration.md).
- MCAgents and the other soft dependencies: [Plugin Dependencies](.agents/integrations/hard-dependencies.md).

## Documentation

### Architecture and API

- [Repository Map](.agents/architecture/repository-map.md): classes, entry points, tests
- [Repository Rules](.agents/architecture/repository-rules.md): standing rules and conventions
- [Module Isolation](.agents/architecture/module-isolation.md): pure Java layers
- [Safe Degradation](.agents/architecture/safe-degradation.md): fail-closed and fail-soft behaviour
- [Storage Boundary](.agents/architecture/pdc-storage.md): what lives in the item and what in the database
- [Skill Provider Contract](.agents/api/skill-provider-contract.md): the provider and the `api` types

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
- [Server Jar Export](.agents/build/server-jar-export.md): the distributed jar
- [Verification Gates](.agents/ci/ci-pipeline.md): workflows and local gates
- [Secret Management](.agents/security/secret-management.md): credentials
- [Documentation Placement](.agents/wiki/documentation-placement.md): which wiki page to update

## Skills

For changing this repository:

- [Add a Provider Function](.agents/skills/add-provider-function/SKILL.md): one new API function
- [Build and Test MCIdentitySkills](.agents/skills/build-and-test/SKILL.md): build, test, jar
- [Implement a Feature](.agents/skills/feature-implementation-steps/SKILL.md): layer by layer
- [Add a PDC Field](.agents/skills/add-pdc-field/SKILL.md): extend the item layout
- [Create a Skill Item](.agents/skills/create-skill-item/SKILL.md): build a restricted item
- [Propose Skill Items](.agents/skills/propose-skill-items/SKILL.md): draft definitions
- [Publish a Release](.agents/skills/publish-release/SKILL.md): release branch and publishing
- [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md): keep these docs current

For developers of other plugins (published, public contract only):

- [mcidentityskills-add-custom-skill](skills/mcidentityskills-add-custom-skill/SKILL.md): bring a skill from your own jar
- [mcidentityskills-read-equipped-skills](skills/mcidentityskills-read-equipped-skills/SKILL.md): read the slots and cooldowns
- [mcidentityskills-equip-skill](skills/mcidentityskills-equip-skill/SKILL.md): fill a slot
- [mcidentityskills-create-skill-item](skills/mcidentityskills-create-skill-item/SKILL.md): give a skill item
- [mcidentityskills-check-skill-access](skills/mcidentityskills-check-skill-access/SKILL.md): may this player use it
- [mcidentityskills-listen-skill-events](skills/mcidentityskills-listen-skill-events/SKILL.md): watch or cancel equip and use

## State and History

- [Project Status](.agents/state/project-status.md): current state of the repository
- [Open Work](.agents/state/open-work.md): in-progress and planned work
- [Known Issues](.agents/state/known-issues.md): known bugs and limitations
- [History Index](.agents/history/history-index.md): chronological record of changes
- [Decisions Index](.agents/decisions/decisions-index.md): significant technical decisions

## Working Rules

- Before starting a task, read Project Status and Open Work.
- After changing the repository, update the affected `.agents/` files and add a history entry, as described in [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md).
