---
name: Documentation Placement
description: Which wiki page in MCIdentitySkills documents which surface, and the placement rules specific to this repository.
tags:
  - agents/domain
  - area/wiki
related:
  - "[[repository-rules]]"
source-paths:
  - wiki/
  - README.md
updated: 2026-12-22
---

# Documentation Placement

A change to a user-facing surface updates the matching `wiki/` page in the same commit.

| Change | Page to update |
|---|---|
| Overview, scope versus the core plugin | `wiki/information/overview.md` |
| Modules and packages | `wiki/information/architecture.md` |
| Profession restriction behaviour | `wiki/information/profession-restriction.md` |
| MythicMobs interaction | `wiki/information/mythicmobs.md` |
| PDC keys and item layout | `wiki/reference/pdc.md` |
| Equipped-skill tables and backends | `wiki/reference/equipped-skill-storage.md` |
| `/skill` subcommands, permission nodes | `wiki/reference/commands.md` |
| Public API | `wiki/reference/api.md` |
| MCAgents AI tools | `wiki/reference/ai-tools.md` |
| Config keys and environment variables | `wiki/environments/env.md` |
| Installing, supported platforms | `wiki/environments/installation.md` |
| Runtime and build requirements | `wiki/environments/requirements.md` |
| Tests | `wiki/guides/testing.md` |

## Rules

* The root `README.md` holds only an overview; detailed docs live in `wiki/`.
* Config keys and environment variables are documented only in `wiki/environments/env.md`.
  Do not create a `.env.example`.
* A change visible on the website is mirrored in `MCOriax/mcoriax.github.io`, only from
  that repository's own branch. Never edit it from a branch of this one.
