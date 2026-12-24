---
name: maintain-agent-docs
description: How the agent docs of mcidentity-skills are organized and how to keep them current after every task. Use at the start and end of any task that changes this repository.
metadata:
  tags: agents/skill area/agent-docs
  related: "project-status open-work history-index"
  updated: "2026-12-24"
---

# Maintain Agent Docs

Keeps `AGENTS.md` and `.agents/**` accurate whenever this repository changes.

## When to Use

- At the start and end of every task in this repository.
- When a module, command, workflow or dependency changes.

## Prerequisites

- Audience: `AGENTS.md` and everything under `.agents/` are written for AI agents. Human documentation stays in `README.md` and `wiki/`. Skills for developers of other plugins are in the root `skills/`.
- Scope: these docs cover only `mcidentity-skills`. The MCIdentity core, MythicMobs and MCAgents integrations are documented at contract level in `.agents/integrations/`, with no links into another repository.

## Folder Map

| Folder | Content |
|--------|---------|
| `.agents/architecture/` | Module isolation, storage boundary, repository map and rules, safe degradation. |
| `.agents/api/` | The public contract other plugins compile against. |
| `.agents/storage/` | Database backends. |
| `.agents/items/` | Skill item PDC layout, read budget, tampering. |
| `.agents/access/` | Profession restriction and equip rules. |
| `.agents/integrations/` | MCIdentity, MythicMobs and plugin dependencies. |
| `.agents/threading/` | Folia threading model. |
| `.agents/build/`, `.agents/ci/` | Gradle rules, server jar, verification gates. |
| `.agents/security/`, `.agents/wiki/` | Secret handling, wiki placement. |
| `.agents/skills/{skill-name}/SKILL.md` | Procedures, one folder per skill. |
| `.agents/state/` | `project-status.md`, `open-work.md`, `known-issues.md`. |
| `.agents/history/` | `history-index.md` and `{YYYY}/{MM}/{YYYY-MM-DD}-{slug}.md`. |
| `.agents/decisions/` | `decisions-index.md` and `{NNNN}-{slug}.md`. |

`.agents/plans/` is local only and ignored by `.gitignore`. `.agents/build/` is re-included in `.gitignore` because `build/` is otherwise ignored.

## Rules

- Every skill, in `skills/` and `.agents/skills/`, stands alone: one job, followable with only its `SKILL.md`.
- When a provider function changes, the `skills/` file that shows it changes in the same commit.
- File names are lowercase kebab-case and unique across all of `.agents/`.
- Inside `.agents/` link with wikilinks by file name, such as `[[module-isolation]]`. In `AGENTS.md` use relative Markdown links only.
- Every file starts on line 1 with frontmatter: `name`, then `description`, then optional `tags`, `related` (quoted wikilinks), `source-paths`, `updated`, plus `date` and `status` for history and decisions.
- Give every file exactly one type tag: `agents/entry`, `agents/overview`, `agents/domain`, `agents/skill`, `agents/state`, `agents/history` or `agents/decision`.

## Steps

1. Read `AGENTS.md`, [[project-status]], [[open-work]] and [[known-issues]], then the docs whose `source-paths` cover the files you will change.
2. While working, update the affected domain doc, skill and the `AGENTS.md` repository map as soon as they become inaccurate.
3. When you start unfinished work, add it to [[open-work]]. When you finish an item or fix an issue, remove it from [[open-work]] or [[known-issues]].
4. Record a significant technical choice as the next `{NNNN}-{slug}.md` in `.agents/decisions/` and list it in [[decisions-index]].
5. At the end, write `.agents/history/{YYYY}/{MM}/{YYYY-MM-DD}-{slug}.md` and add it to the top of [[history-index]].
6. Update [[project-status]] (snapshot, health, Last Change) and the `updated` date of every file you changed.
7. Check that file names are unique, every file has frontmatter, every wikilink resolves and every link in `AGENTS.md` resolves.

## Verification

```bash
find .agents -name '*.md' -exec basename {} \; | sort | uniq -d
for f in AGENTS.md $(find .agents -name '*.md' -not -path '.agents/plans/*'); do head -n1 "$f" | grep -qx -- '---' || echo "$f"; done
```

Both commands print nothing when the docs are consistent.

## Related

- [[project-status|Project Status]]
- [[history-index|History Index]]
