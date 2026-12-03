---
name: Documentation Placement
description: Which wiki page in MCIdentitySkill documents which surface, and the placement rules specific to this repository.
---

# Documentation Placement

A change to a user-facing surface updates the matching `wiki/` page in the same commit.

| Change | Page to update |
|---|---|
| Overview, scope versus the core plugin | [`../../wiki/information/overview.md`](../../wiki/information/overview.md) |
| Modules and packages | [`../../wiki/information/architecture.md`](../../wiki/information/architecture.md) |
| Profession restriction behaviour | [`../../wiki/information/profession-restriction.md`](../../wiki/information/profession-restriction.md) |
| MythicMobs interaction | [`../../wiki/information/mythicmobs.md`](../../wiki/information/mythicmobs.md) |
| PDC keys and item layout | [`../../wiki/reference/pdc.md`](../../wiki/reference/pdc.md) |
| Equipped-skill tables and backends | [`../../wiki/reference/equipped-skill-storage.md`](../../wiki/reference/equipped-skill-storage.md) |
| `/skill` subcommands, permission nodes | [`../../wiki/reference/commands.md`](../../wiki/reference/commands.md) |
| Public API | [`../../wiki/reference/api.md`](../../wiki/reference/api.md) |
| MCAgents AI tools | [`../../wiki/reference/ai-tools.md`](../../wiki/reference/ai-tools.md) |
| Config keys and environment variables | [`../../wiki/environments/env.md`](../../wiki/environments/env.md) |
| Installing, supported platforms | [`../../wiki/environments/installation.md`](../../wiki/environments/installation.md) |
| Runtime and build requirements | [`../../wiki/environments/requirements.md`](../../wiki/environments/requirements.md) |
| Tests | [`../../wiki/guides/testing.md`](../../wiki/guides/testing.md) |

## Rules

* The root `README.md` holds only an overview; detailed docs live in `wiki/`.
* Config keys and environment variables are documented only in `wiki/environments/env.md`.
  Do not create a `.env.example`.
* A change visible on the website is mirrored in `MCOriax/mcoriax.github.io`, only from
  that repository's own branch. Never edit it from a branch of this one.
