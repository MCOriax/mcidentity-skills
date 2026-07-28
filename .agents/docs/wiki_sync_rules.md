---
name: wiki-sync-rules
description: Mandate to update the matching wiki/ page for any user-facing change in the same pull request.
---

# Docs: Wiki Sync Rules

## Mandate

Any change to a user-facing surface MUST update the matching `wiki/` page in the
same pull request:

| Change | Update |
|---|---|
| PDC keys / item layout | `wiki/pdc.md` |
| Profession restriction behaviour | `wiki/professions.md` |
| MythicMobs interaction | `wiki/mythicmobs.md` |
| CLI / commands | `wiki/commands.md` |
| Public API | `wiki/api.md` |
| Config settings | `wiki/environment.md` |
| Install / platforms | `wiki/installation.md` |
| Architecture / modules | `wiki/system.md` |
| Tests | `wiki/testing.md` |

## Rules

* The root `README.md` holds only an overview — detailed docs live in `wiki/`.
* Use lowercase filenames with hyphens for multi-word pages (e.g.
  `getting-started.md`).
* Config settings and environment variables belong exclusively in
  `wiki/environment.md`; do not create a `.env.example`.
* When a change is user-visible on the website too, mirror it in
  `mcoriax/mcoriax.github.io` — but only from that repository's own branch and
  its own agent instructions.
