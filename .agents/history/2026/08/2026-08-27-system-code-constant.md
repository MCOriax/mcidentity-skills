---
name: 2026-08-27 system_code Constant and Duplicate Instruction Cleanup
description: Task record for the SonarQube system_code constant fix and the shared-set duplicate cleanup.
tags:
  - agents/history
  - area/tasks
date: 2026-08-27
---

# 2026-08-27 system_code Constant and Duplicate Instruction Cleanup

Status: done

## 2026-08-27

### Confirmed plan

Request: fix the SonarQube `java:S1192` finding on `MongoDB.java`, remove the
instructions this repository duplicates from the shared set, and do the work on
convention-named branches instead of the tool-preset `claude/` branch it arrived on.

| # | Title | Scope | Repository | Branch | Files / areas | PR |
|---|---|---|---|---|---|---|
| 1 | Task record | Write the confirmed plan before any of it is built. | mcidentity-skill | `chore/system-code-constant-plan` | `.agents/memory/tasks/system-code-constant.md`, `.agents/INDEX.md` | #15 |
| 2 | Constant for the duplicated `system_code` literal | Extract the field name to a constant and reference it from all four sites. | mcidentity-skill | `refactor/system-code-constant` | `common/src/main/java/io/github/mcoriax/mcidentityskill/common/db/MongoDB.java` | #16 |
| 3 | Remove instructions duplicated from the shared set | Delete the eleven stale local copies and re-point every reference at the connector. | mcidentity-skill | `chore/duplicated-instruction` | `.agents/git/`, `.agents/planning/`, `.agents/rules/`, `.agents/creators/`, `.agents/prompts/`, `.agents/INDEX.md`, `AGENTS.md` | #17 |
| 4 | Release | Version, changelog, index rows, and the closing entry on this record. | mcidentity-skill | `chore/release` | `gradle.properties`, `wiki/logs/0/3/1/`, `wiki/logs/INDEX.md`, this record | #18 |

Branches stack in dependency order: task 1 off `master`, task `k` off task `k-1`.

### Decisions taken at intake

* **The finding is real.** `"system_code"` occurs four times in `MongoDB.java` — the
  unique index, the upsert filter, the insert branch of that upsert, and the read in
  `getSkills()`. Three of the four have to agree for a written document to be readable,
  so the repetition is a correctness coupling expressed only as repeated text.
* **Nothing to remove for GitLab.** A repository-wide search for `gitlab`, `merge
  request`, `glab`, and `.gitlab-ci` returns no match. The request was already satisfied.
* **The `claude/` branch existed locally only.** The remote carried `master` alone, so
  deleting it cost nothing and no remote branch had to be removed.
* **All eleven duplicates are deleted, not declared.** Including `directories.md` and
  `index-creator.md`, which the user approved knowing they encode this repository's
  legacy `INDEX.md` routing.
* **Version bumps to `0.3.1`**, approved at intake — `0.3.0` was released on 2026-08-08,
  so this work needs a directory of its own.

### Task 1 — chore/system-code-constant-plan

Created this record with the confirmed plan above, and registered it under a new
**Memory** section in `.agents/INDEX.md`. `.agents/memory/` did not exist before this
task. Nothing else was touched; the work itself starts at task 2.

### Task 2 — refactor/system-code-constant

Added `SYSTEM_CODE_FIELD` beside the existing `SKILLS`, `EQUIPPED`, and `SLOTS_FIELD`
constants in `MongoDB.java`, and routed all four call sites through it: the unique index
in `initializeSchema()`, the upsert filter and the `setOnInsert` branch in
`createSkill(...)`, and the read in `getSkills()`. One `"system_code"` literal is left,
the constant's own initialiser.

The stored field name is unchanged, so `wiki/reference/equipped-skill-storage.md` — the
only page documenting it — stays correct and was not touched. `./gradlew build` passes:
31 tasks, every module compiled and every test green.

Opened issue #14 recording the finding and the verification before the fix landed.

### Task 3 — chore/duplicated-instruction

Deleted the eleven instruction files this repository duplicated from the shared set —
`prompts/branch-and-commit.md`, `planning/task-workflow.md`, all three of `git/`, both
`rules/directories.md` and `rules/versioning.md`, and all four of `creators/`. Every one
matched a shared file by frontmatter `name` with a differing body, so each was a stale
copy taking local precedence over a shared file it could never receive fixes from. No
override table existed to declare any of them, and none was added: this repository now
declares zero overrides. `.agents/git/` and `.agents/creators/` are gone entirely.

Re-pointed every reference that survived the deletion:

* `AGENTS.md` — added the connector bootstrap block verbatim, replaced the five-row
  standing-conventions table with the full trigger table from
  `{shared}/rules/auto-activation.md` mirrored row for row, appended eleven rows for
  this repository's own instructions below it, and added "resolve the shared set" as
  step 2 of the reading order.
* `.agents/INDEX.md` — dropped the Git and Creators sections and the four rows whose
  files went, and said where those conventions are read from now.
* `.agents/rules/repository.md` and `wiki/logs/INDEX.md` — re-pointed at `{shared}`.

A link sweep over every markdown file in the repository resolves every relative link;
nothing dangles.

Two rows of the mirrored table diverge deliberately. The shared table points "project
facts" at `{repo}/.agents/wiki/context/repository-map.md` and routing at
`{repo}/.agents/index/root-index.md`; this repository predates both and keeps its
routing in `INDEX.md` files, so those rows point at `.agents/rules/repository.md`, which
is where those facts actually live here. Migrating to the `.agents/index/**` and
`.agents/wiki/**` layout is the `agents-setup` procedure's job, not this task's.

### Task 4 — chore/release

Bumped `project-version` to `0.3.1` in `gradle.properties` on the approval given at
intake, wrote `wiki/logs/0/3/1/CHANGELOG.md`, and added its row to `wiki/logs/INDEX.md`
newest-first. No `.agents/memory/sessions/` files existed, so no session digest was cut.

Record closed. The `PR` column above is filled with #15, #16, #17, and #18 — written on
this branch rather than on task 1's, so no branch below it needs a rebase. Issue #14
holds the SonarQube finding and its verification. Merging is not done: it waits on
review, in order 1 to 4.
