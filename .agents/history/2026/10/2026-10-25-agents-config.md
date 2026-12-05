---
name: 2026-10-25 Agents Config
description: Record of the agents block (model and token, global by default) that resolves against MCAgents' own agents.model and agents.token.
tags:
  - agents/history
  - area/tasks
date: 2026-10-25
---

# 2026-10-25 Agents Config

*Opened on project version 0.4.0.*

*Closed on version 0.5.0, cut with the owner's approval.*

**Status:** done — 3 of 3

## Goal

MCIdentitySkill's agent work runs on a model and an OpenRouter key chosen in its own
`config.yml`, and by default shares whatever MCAgents is configured with, so the owner
sets the model and key once for the whole server.

## Objective

* `config.yml` (the engine, spigotmc, papermc and foliamc copies) carries
  `agents.model: global` and `agents.token: global`.
* `AgentsSettings` reads the block; a `global` value resolves at runtime from MCAgents'
  `getAgentsModel()` / `getAgentsToken()` (MCAgents 6.2.0) by reflection, with no compile
  dependency on MCAgents.
* `AbstractMCIdentitySkillPlugin` exposes `getAgentsSettings()`, `getAgentsModel()` and `getAgentsToken()`, and
  logs which model is in use on enable — never the key.
* `./gradlew build` passes with the new `bukkit` tests; the chain merges in order and
  Publish/Release are green.

## Detail and constraints

* MCIdentitySkill sends no prompts to MCAgents — it only registers read-only tools — so no
  call site changes model or key; the getters are there for the tools and for other
  plugins.
* MCPaimon/mcagents 6.2.0 (already released) provides the getters `global` resolves
  against. The same block ships in MCIdentity 4.9.0; this add-on carries its own copy and
  needs no newer core.

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| What `global` resolves against | MCAgents 6.2.0's public `getAgentsModel()` / `getAgentsToken()` on its plugin class, looked up on every call. |
| MCAgents older than 6.2.0 | Fall back to the provider's `getDefaultModel()` / `getServerApiKey()`, which give the same values. |
| A non-global value | Used as written; the model is lower-cased (`{platform}/{model}`). |
| Where the settings live | A field on `AbstractMCIdentitySkillPlugin`, read on enable; the plugin has no reload path. |
| Version | `0.5.0`: a new configuration block, no break. |

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Task record | `chore/agents-config-plan` | #30 |
| 2 | Agents block with global fallback | `feat/agents-config` | #31 |
| 3 | Release | `release/0.5.0` | #32 |

## Entries

### Task 1 — chore/agents-config-plan

Record created before any of the work, with the task list above, and its row added to
`.agents/index/memory-index.md`. Nothing else changed.
Next: task 2 adds the `agents` block and its resolution.

### Task 2 — feat/agents-config

* `bukkit.config.AgentsSettings` reads `agents.model` / `agents.token` (default
  `global`, model lower-cased); `MCAgentsGlobal` resolves `global` from MCAgents'
  `getAgentsModel()` / `getAgentsToken()`, falling back to the provider's
  `getDefaultModel()` / `getServerApiKey()` on MCAgents older than 6.2.0.
* `AbstractMCIdentitySkillPlugin` reads the block on enable, logs the model (never the key), and exposes
  `getAgentsSettings()`, `getAgentsModel()` and `getAgentsToken()`.
* The engine, spigotmc, papermc and foliamc `config.yml` copies gain the `agents`
  block; `wiki/environments/env.md` documents it and `wiki/guides/testing.md` lists
  the new `AgentsSettingsTest` (4 tests). `bukkit` already had JUnit 6.1.2, so its
  `build.gradle` is unchanged.
* Next: the release task.

### Task 3 — release/0.5.0

Cut version 0.5.0 with the owner's approval: `project-version` bumped, and
`wiki/logs/0/5/0/CHANGELOG.md` covers #30 and #31, with its row in the logs index.
The `PR` column above is filled and the record is closed. Publish tags `v0.5.0` when this
branch's pull request merges.
