---
name: task-system-code-constant
description: Task record for the SonarQube system_code constant fix and the shared-set duplicate cleanup.
status: in-progress
---

# Task — system_code constant and duplicate instruction cleanup

## 2026-08-27

### Confirmed plan

Request: fix the SonarQube `java:S1192` finding on `MongoDB.java`, remove the
instructions this repository duplicates from the shared set, and do the work on
convention-named branches instead of the tool-preset `claude/` branch it arrived on.

| # | Title | Scope | Repository | Branch | Files / areas | PR |
|---|---|---|---|---|---|---|
| 1 | Task record | Write the confirmed plan before any of it is built. | mcidentity-skill | `chore/system-code-constant-plan` | `.agents/memory/tasks/system-code-constant.md`, `.agents/INDEX.md` | |
| 2 | Constant for the duplicated `system_code` literal | Extract the field name to a constant and reference it from all four sites. | mcidentity-skill | `refactor/system-code-constant` | `common/src/main/java/io/github/mcoriax/mcidentityskill/common/db/MongoDB.java` | |
| 3 | Remove instructions duplicated from the shared set | Delete the eleven stale local copies and re-point every reference at the connector. | mcidentity-skill | `chore/duplicated-instruction` | `.agents/git/`, `.agents/planning/`, `.agents/rules/`, `.agents/creators/`, `.agents/prompts/`, `.agents/INDEX.md`, `AGENTS.md` | |
| 4 | Release | Version, changelog, index rows, and the closing entry on this record. | mcidentity-skill | `chore/release` | `gradle.properties`, `wiki/logs/0/3/1/`, `wiki/logs/INDEX.md`, this record | |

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
