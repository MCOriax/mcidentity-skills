# Changelog — 0.5.0

**Released:** 2026-10-25

Adds an `agents` block to `config.yml` that picks the AI model and OpenRouter key
MCIdentitySkill's agent work runs on. Both default to `global`, which shares whatever
MCAgents itself is configured with, so the owner sets the model and key once for the
whole server. Server owners: nothing to do; existing servers keep today's behaviour.
The `global` lookup uses MCPaimon/mcagents 6.2.0 and falls back on older MCAgents
builds. No new minimum MCIdentity version.

## Added

- `agents.model` and `agents.token` in the engine, spigotmc, papermc and foliamc
  `config.yml` copies, both `global` by default (#31).
- `AgentsSettings` and `MCAgentsGlobal` (`bukkit`, package `config`): read the block
  (model lower-cased) and resolve `global` at runtime from MCAgents' `getAgentsModel()`
  / `getAgentsToken()` by reflection, falling back to the provider's
  `getDefaultModel()` / `getServerApiKey()` on MCAgents older than 6.2.0 (#31).
- `AbstractMCIdentitySkillPlugin#getAgentsSettings()`, `getAgentsModel()` and `getAgentsToken()`; the plugin
  logs which model is in use on enable, never the key (#31).
- `AgentsSettingsTest` in `bukkit` (#31).
- `.agents/memory/tasks/agents-config.md`, the task record for this release (#30).

## Changed

- `wiki/environments/env.md` documents the `agents` block and what `global` means;
  `wiki/guides/testing.md` lists the new tests (#31).
