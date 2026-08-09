---
name: commit-conventions
description: Conventional Commits formatting rules for commit messages.
---

# Git: Commit Conventions

Use Conventional Commits: `type(optional scope): description`.

## Types

`feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`,
`chore`, `revert`.

## Scopes

Prefer a module or subsystem scope, e.g. `feat(pdc):`, `feat(skill):`,
`fix(profession):`, `fix(mythicmobs):`, `fix(folia):`, `docs(wiki):`.

## Rules

* Subject line in plain text, imperative mood, no trailing period.
* No links and no issue-tracker IDs in the message.
* Body (optional) explains what and why as short bullet points.
* Commit each change or group of related changes; do not batch an entire
  session into one commit. Always review the diff before committing.

## Examples

```
feat(pdc): store the skill profession on the item

- Add the profession key to the skill item codec
- Deny equipping when the active profession differs
```

```
fix(folia): write the modified skill item on the owning region thread
```

## Scope

**This format applies to commit messages only. Pull request titles use a
different format** — a plain, human-readable phrase with no `feat:` / `fix:` /
`chore:` prefix. See
[`pull-request-template.md`](pull-request-template.md).
