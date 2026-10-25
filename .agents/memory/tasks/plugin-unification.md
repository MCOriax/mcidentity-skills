---
name: memory-task-plugin-unification
description: Record of the cross-plugin unification — shared Publish/Release workflows from MCEngine/actions, Minecraft 26.3 support, and a tools/ sub-project for MCAgents.
---

# Task — Plugin Unification

*Opened on project version 0.3.1. The version is unchanged by this work.*

## Goal

Every MCEngine-family plugin releases the same way, builds against the latest Minecraft
release, and exposes its features to MCAgents as AI tools — without each repository
carrying its own copy of the logic.

## Objective

* `.github/workflows/publish.yml` and `release.yml` exist here and only call the shared
  workflows in `MCEngine/actions`.
* The platform modules compile against the Minecraft 26.3 server APIs, and
  `./gradlew build` passes.
* A `tools/` sub-project at the repository root provides MCAgents `AITool`s, following
  `MCPaimon/mcagents/TOOL_CREATOR.md`.

## Detail and constraints

* The `platforms/engine` universal-jar architecture from MCIdentity is already in place
  here (engine bundles spigotmc, papermc and foliamc and picks the scheduler at runtime),
  so no structural change is made to it.
* `project-version` is not bumped and no `wiki/logs/` directory is created, so there is
  no release task in this chain.
* The same branch names are used in every plugin repository; `MCEngine/actions` merges
  first, and the tools task waits for `MCPaimon/mcagents`.

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Task record | `chore/plugin-unification-plan` | |
| 2 | Shared Publish and Release callers | `ci/release-workflows` | |
| 3 | Minecraft 26.3 support | `build/minecraft-26-3` | |
| 4 | MCAgents tools sub-project | `feat/agent-tools` | |

## Entries

### Task 1 — chore/plugin-unification-plan

Record created before any of the work, with the task list above. Nothing else changed.

### Task 2 — ci/release-workflows

Added `.github/workflows/publish.yml` and `release.yml` as thin callers of
`MCEngine/actions` (merged there first). Release attaches `MCIdentitySkill-{version}.jar` from
`platforms/engine`.
The next task depends on nothing from this one.

### Task 2 follow-up — fix/release-package-access

The shared workflows now pass the package token to every Gradle step
(MCEngine/actions#2), and their Release build asks for `packages: read`, so the
Release caller grants it. Without it the run failed to start.

### Task 3 — build/minecraft-26-3

The spigot, paper and folia APIs moved to the 26.3 line (spigot `26.3-R0.1-SNAPSHOT`,
paper `26.3.build`, folia `26.3.build.5-alpha`, because Folia has no stable 26.3 build
yet). The engine layout already matched MCIdentity, so nothing structural changed.
`./gradlew build` passes locally.

### Task 4 — feat/agent-tools

Added the pure Java `tools` module (`mcidentity-skill-tools`, shaded into the engine jar
only; `bukkit` depends on it `compileOnly` so its published POM stays clean). It carries
two read-only, self-only tools for normal players: `get_my_equipped_skills` (active
identity profession, filled slots with name, code, profession and cooldown) and
`get_my_skill_cooldowns` (ready or seconds left per equipped skill). Callers that are not
an online player are refused. MCAgents is bound by reflection — `MCAgentsToolAdapter`
builds an `AITool` proxy from the MCAgents class loader — and `MCAgentsToolRegistrar`
registers the tools on enable; MCAgents is a `softdepend` in every descriptor. Documented
in `wiki/reference/ai-tools.md`; `SkillToolsTest` covers the adapter and the caller check.
Left: MCAgents has no `unregisterTool`, so after a reload of this add-on alone the old
tools stay registered and answer "unavailable" until MCAgents restarts.
