---
name: 2026-12-05 Update Agent Docs
description: Rebuilt the agent docs of mcidentity-skill into the domain, skill, state, decision and history layout.
tags:
  - agents/history
  - area/agent-docs
date: 2026-12-05
related:
  - "[Maintain Agent Docs](../../../skills/maintain-agent-docs/SKILL.md)"
---

# 2026-12-05 Update Agent Docs

## Summary

Reorganized `AGENTS.md` and `.agents/` into domain folders, skills, state, decisions and history. Docs only: no code, build or version change.

## Changes

- `.gitignore`: ignore `.agents/plans/` and re-include `.agents/build/`.
- `AGENTS.md`: rewritten as the entry summary and index.

## Verification

- `./gradlew build`: not run.
- Duplicate name, frontmatter, wikilink and `AGENTS.md` link checks: pass.

## Agent Docs Updated

- Created: [Maintain Agent Docs](../../../skills/maintain-agent-docs/SKILL.md), [Build and Test MCIdentitySkill](../../../skills/build-and-test/SKILL.md), [Publish a Release](../../../skills/publish-release/SKILL.md), [Propose Skill Items](../../../skills/propose-skill-items/SKILL.md), [[project-status]], [[open-work]], [[known-issues]], [[decisions-index]] with records 0001 to 0005, [[history-index]].
- Moved and rewritten from `knowledge/`, `rules/`, `ethics/`, `performance/`, `dependencies/`, `deploy/`, `workflows/`, `security/`, `wiki/context/`: [[profession-restriction]], [[equipped-skills]], [[skill-item-pdc]], [[mcidentity-integration]], [[mythicmobs-integration]], [[hard-dependencies]], [[folia-threading-model]], [[pdc-read-budget]], [[pdc-tampering]], [[repository-rules]], [[repository-map]], [[safe-degradation]], [[storage-backends]], [[gradle-multi-project-rules]], [[engine-jar-export]], [[ci-pipeline]], [[documentation-placement]].
- Updated in place: [[skill-provider-contract]], [[module-isolation]], [[pdc-storage]], [[secret-management]].
- Updated skills: [Implement a Feature](../../../skills/feature-implementation-steps/SKILL.md), [Create a Platform Implementation](../../../skills/create-platform-implementation/SKILL.md), [Add a PDC Field](../../../skills/add-pdc-field/SKILL.md), [Create a Skill Item](../../../skills/create-skill-item/SKILL.md).
- Migrated task records from `.agents/memory/tasks/` into history: [[2026-08-27-agents-setup]], [[2026-08-27-system-code-constant]], [[2026-10-25-agents-config]], [[2026-10-25-plugin-unification]], [[2026-10-30-plugin-refactor]], [[2026-11-08-gradle-plugin-adoption]], [[2026-11-12-tool-permissions]], [[2026-11-13-mythicmobs-softdepend]], [[2026-11-14-profession-wearing]], [[2026-11-14-softdepend-universe]].
- Removed: `.agents/index/`, `.agents/tools/*.json` (tool definitions with no implementation in the repository), `.agents/memory/state/repository-state.md` and `.agents/memory/decisions/shared-scheduler.md` (folded into state and decision 0001), `.agents/deploy/github-packages-publishing.md` (folded into [Publish a Release](../../../skills/publish-release/SKILL.md)), and the emptied `rules/`, `knowledge/`, `ethics/`, `performance/`, `dependencies/`, `deploy/`, `workflows/`, `prompts/`, `memory/` folders.

## Follow-ups

- [ ] Review the pull request, tracked in [[open-work]].
