---
name: branching-strategy
description: Branch-off-master strategy, naming rules, and change tagging for this repository.
---

# Git: Branching Strategy

## Base

* Branch every feature off the repository's default branch (`master`). Never
  commit directly to `master` or `main`.
* One task per branch, one pull request per branch, merged separately.
* Keep branches short-lived and rebased on the default branch.
* For multi-task work, branches **stack in dependency order** — task 1 branches
  off the default branch, task `k` branches off task `k-1`. See
  [`../planning/task-workflow.md`](../planning/task-workflow.md).

## Naming

* Follow `{type}/{primary-noun}`, e.g. `feat/skill-item`, `fix/profession-match`.
* Allowed types: `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`,
  `build`, `ci`, `chore`, `revert`.
* Do not use preset prefixes (e.g. `claude/`, `codex/`). If a branch violates
  the convention, recreate it under the correct name and delete the incorrect
  one, or present options to the user.

## Change Tags

Distinguish the nature of the change so reviewers know the blast radius:

* **PDC layout changes** — any change to the keys written onto a skill item.
  These are the highest risk in this repository: items already in players'
  inventories carry the old layout and must keep working. Call them out
  explicitly in the PR body.
* **Engine / cross-platform adjustments** — changes touching the schedulers or
  any `platforms:*` module (affects the shaded engine jar).
* **Pure API additions** — changes confined to `api` and `common` with no
  platform impact. Lower risk and reviewable independently.
