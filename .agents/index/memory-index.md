---
name: memory-index
description: Index of .agents/memory/ — task records and live repository state for the MCIdentitySkill repository.
---

# Memory Index

**Scope:** `.agents/memory/`
**Parent:** [`root-index.md`](root-index.md)

Read this index every session and load only the rows whose scope matches the request, so
work continues rather than restarting. Memory is always local and is never shared. Any
file added to or removed from `.agents/memory/` is reflected here in the same commit.

## State

| File | Purpose |
|---|---|
| [`../memory/state/repository-state.md`](../memory/state/repository-state.md) | What currently exists, what the stack is, what is not built yet, and the next obvious step. |

## Tasks

| File | Purpose |
|---|---|
| [`../memory/tasks/agents-setup.md`](../memory/tasks/agents-setup.md) | Adopting the shared instruction set: the connector, the index tree, and both wiki trees. |
| [`../memory/tasks/system-code-constant.md`](../memory/tasks/system-code-constant.md) | The SonarQube `system_code` constant fix and the removal of eleven duplicated instructions. Done. |
| [`../memory/tasks/plugin-unification.md`](../memory/tasks/plugin-unification.md) | Record of the shared release workflows, Minecraft 26.3 support, the MCAgents tools sub-project and the release-branch publish gate; closed by release 0.4.0. |
| [`../memory/tasks/agents-config.md`](../memory/tasks/agents-config.md) | Record of the `agents` block (model and token, `global` by default) resolved against MCAgents' own settings; closed by release 0.5.0. |
| [`../memory/tasks/plugin-refactor.md`](../memory/tasks/plugin-refactor.md) | Record of the `/skill` permission audit and the single-responsibility split of the oversized classes; closed by release 0.7.0. |
| [`../memory/tasks/gradle-plugin-adoption.md`](../memory/tasks/gradle-plugin-adoption.md) | Record of moving the root build onto the shared `io.github.mcengine.build-logic` convention plugin; closes with release 0.7.1. |
| [`../memory/tasks/tool-permissions.md`](../memory/tasks/tool-permissions.md) | Record of giving every AI tool a permission node for MCAgents to filter by; closes with release 0.8.0. |
| [`../memory/tasks/mythicmobs-softdepend.md`](../memory/tasks/mythicmobs-softdepend.md) | Record of making MythicMobs a soft dependency so the plugin loads and writes its data folder without it; closes with release 0.8.1. |
| [`../memory/tasks/profession-wearing.md`](../memory/tasks/profession-wearing.md) | Record of keying equipped skills by the player UUID and checking the worn profession for MCIdentity 5.0.0; closes with release 0.9.0. |
| [`../memory/tasks/softdepend-universe.md`](../memory/tasks/softdepend-universe.md) | Record of listing MCMultiverse and MCRealm under `softdepend` in every `plugin.yml`; closes with release 0.9.1. |

## Decisions

| File | Purpose |
|---|---|
| [`../memory/decisions/shared-scheduler.md`](../memory/decisions/shared-scheduler.md) | Why the add-on shares the core's scheduler types but keeps its own `Schedulers` registry. |
