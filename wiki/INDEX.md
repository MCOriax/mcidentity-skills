---
name: wiki-index
description: Index of wiki/ — project documentation for the MCIdentitySkill add-on.
---

# Wiki Index

**Scope:** `wiki/`
**Parent:** [root-index](../INDEX.md)

Any page added to or removed from `wiki/` is reflected here in the same commit.
This index never writes into `.agents/`.

## Information

| File | Purpose |
|---|---|
| [`information/overview.md`](information/overview.md) | What the add-on is, the two decisions that define it, and its scope boundary. |
| [`information/profession-restriction.md`](information/profession-restriction.md) | How an item's profession is matched against the active identity. |
| [`information/mythicmobs.md`](information/mythicmobs.md) | Skill casting through MythicMobs and the boundary around it. |
| [`information/architecture.md`](information/architecture.md) | Module layout and architecture. |

## Reference

| File | Purpose |
|---|---|
| [`reference/pdc.md`](reference/pdc.md) | The skill item PDC key layout and its types. |
| [`reference/commands.md`](reference/commands.md) | `/skill` subcommands and their permission nodes. |
| [`reference/equipped-skill-storage.md`](reference/equipped-skill-storage.md) | Where equipped skill state lives and why there is no database. |
| [`reference/api.md`](reference/api.md) | Developer API for integrating plugins. |

## Environments

| File | Purpose |
|---|---|
| [`environments/requirements.md`](environments/requirements.md) | What the plugin must do and what it needs to run. |
| [`environments/installation.md`](environments/installation.md) | Installing and building the plugin. |
| [`environments/env.md`](environments/env.md) | Configuration keys and environment variables. |

## Guides

| File | Purpose |
|---|---|
| [`guides/testing.md`](guides/testing.md) | Running the unit test suite. |

## Child Indexes

| Index | Scope | Load when |
|---|---|---|
| [`logs/INDEX.md`](logs/INDEX.md) | Versioned change logs | You need release history or must record a change. |
