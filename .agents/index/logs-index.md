---
name: logs-index
description: Release history of the MCIdentitySkill add-on, newest first — one row per version directory.
---

# Logs Index

**Scope:** `wiki/logs/`
**Parent:** [`root-index.md`](root-index.md)

Versions are listed **newest first**, one row per version directory. Creating a new
version directory is itself a version claim and requires explicit user approval — see
`agents://rules/versioning.md`. Any version directory added is reflected here in the same
commit.

## Versions

| Version | Summary | Files |
|---|---|---|
| [`0/7/1`](../../wiki/logs/0/7/1/CHANGELOG.md) | The build applies the shared `io.github.mcengine.build-logic` Gradle convention plugin. | `CHANGELOG.md` |
| [`0/7/0`](../../wiki/logs/0/7/0/CHANGELOG.md) | Every `/skill` subcommand requires its own permission node, and the oversized classes are split into single-responsibility files. | `CHANGELOG.md` |
| [`0/6/0`](../../wiki/logs/0/6/0/CHANGELOG.md) | Each of the nine `agents` modalities read on its own, resolving `global` from MCAgents 6.3.0. | `CHANGELOG.md` |
| [`0/5/0`](../../wiki/logs/0/5/0/CHANGELOG.md) | An `agents` block whose model and key default to `global`, shared with MCAgents 6.2.0. | `CHANGELOG.md` |
| [`0/4/0`](../../wiki/logs/0/4/0/CHANGELOG.md) | Minecraft 26.3 support, the core's scheduler and central transport shared, MCAgents skill tools, and publishing gated on a merged `release/{version}` pull request. | `CHANGELOG.md` |
| [`0/3/1`](../../wiki/logs/0/3/1/CHANGELOG.md) | SonarQube `system_code` constant, and the shared instruction set adopted through the connector. | `CHANGELOG.md` |
| [`0/3/0`](../../wiki/logs/0/3/0/CHANGELOG.md) | Agent instruction and documentation architecture added to the repository. | `CHANGELOG.md` |
