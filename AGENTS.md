---
name: agents-entry-point
description: Entry point for agents working in MCIdentitySkill — connector bootstrap, auto-activation contract, trigger table, and routing.
---

# AGENTS.md

This repository is the **MCIdentitySkill plugin**: a Gradle multi-project build (`api`,
`common`, `bukkit`, `platforms:*`) that ships profession-restricted skill items across
SpigotMC, PaperMC, and Folia from one universal jar. It is an **add-on** to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin, not a fork of it.

## Shared Instruction Set

The conventions this repository follows — branching, commits, pull requests, task
workflow, the creators — live in the shared instruction set served by the
**`lxagents-agents-base`** MCP server. This repository carries only what is its own.
**Resolve the shared set before doing any work:**

1. If the `lxagents-agents-base` connector is available in this session, that is the
   shared set. Its files are addressed as `agents://{folder}/{file}.md`.
2. Read `agents://manifest.json` once. It lists every shared file with its `name`, path
   and description — one read instead of twenty, and it is what the routing tables below
   are checked against.
3. Read `agents://index/root-index.md` and route from there. Do not bulk-read the set.
4. If the connector is not available, say so plainly and continue with this repository's
   local instruction set only. **Do not reconstruct the missing rules from memory, and do
   not clone or copy them into this repository.**

Never commit shared content into this repository. A file that can be read from `agents://`
must not exist here as a copy — see `agents://rules/duplicate-instruction-audit.md`.

**Local overrides shared.** A file in `.agents/` whose `name` matches a shared file's
`name` replaces that shared file entirely for this repository. The current overrides are
listed in [`.agents/index/root-index.md`](.agents/index/root-index.md); there are none.

## Auto-Activation

The instruction set is **always active** — the local `.agents/` set and the shared set
together. It applies to every task in this repository whether or not the user mentions it,
links to it, or asks for it. Treat these files as standing orders, not as optional
reference material.

At the start of every session, before doing any work:

1. Read `AGENTS.md` (this file).
2. Resolve the shared set per the bootstrap above.
3. Read [`.agents/index/root-index.md`](.agents/index/root-index.md).
4. Read [`.agents/index/memory-index.md`](.agents/index/memory-index.md) and load only the
   memory rows whose scope matches the current request, so you continue prior work instead
   of restarting it.
5. Load the four mandatory standard files, whatever the request looks like.
6. Match the request against the trigger table below and load the instruction files it
   names, local first, shared second.

Four files load on **every** request rather than on a trigger — the task workflow, the
branching strategy, the commit conventions, and the discovery protocol — along with the
two permission gates that ride with them: ask before opening a pull request, ask before
merging. See `agents://rules/shared-instructions.md` §H.

If a rule conflicts with a habit, a default, or a template you would otherwise follow, the
rule wins. If it conflicts with an explicit instruction from the user in this session, the
user wins — and you say out loud which rule you are setting aside.

## Trigger table

The authority behind this table is `agents://rules/auto-activation.md`, mirrored
row-for-row below. The four mandatory standard files are deliberately **not** rows here;
they load unconditionally under Auto-Activation above.

| When you are about to… | Load and obey |
|---|---|
| Take in any new request of more than one step | `agents://planning/task-workflow.md` |
| Create a branch | `agents://git/branching-strategy.md` |
| Write a commit message | `agents://git/commit-conventions.md` |
| Open or update a pull request | `agents://git/pull-request-template.md` |
| Write **any** commit, tag, PR, comment, or file that will be committed or posted | `agents://rules/no-session-links.md` |
| Wonder whether something is local or shared, or need to override a shared rule | `agents://rules/shared-instructions.md` |
| Decide where a new file goes | `agents://rules/directories.md` |
| Resolve, connect, or fail to reach the shared set | `agents://rules/mcp-connector.md` |
| Add, move, rename, or delete any file in a set or in `wiki/` | `agents://creators/index-creator.md` |
| Write a rule or instruction | `agents://creators/instruction-creator.md` |
| Write documentation, an SOP, or a domain guideline | `agents://creators/information-creator.md` |
| Change code or structure that a document describes | `agents://rules/change-propagation.md` |
| Record progress, a decision, or session state | `agents://creators/memory-creator.md` |
| Touch anything that carries a version number | `agents://rules/versioning.md` |
| Record a release | `agents://creators/changelog-creator.md` |
| Report finished work back to the user | `agents://rules/work-summary.md` |
| Need project facts, commands, or orientation | [`.agents/wiki/context/repository-map.md`](.agents/wiki/context/repository-map.md) |
| Do anything at all in this project | [`.agents/rules/repository.md`](.agents/rules/repository.md) |

Rows for this repository's own instructions, appended below the mirrored set:

| When you are about to… | Load and obey |
|---|---|
| Plan a change that crosses `api`, `common`, and a platform module | [`.agents/planning/feature-implementation-steps.md`](.agents/planning/feature-implementation-steps.md) |
| Review a change touching items, inventories, or scheduling | [`.agents/prompts/folia-compatibility-check.md`](.agents/prompts/folia-compatibility-check.md) |
| Propose skill items for a profession | [`.agents/prompts/skill-item-generator.md`](.agents/prompts/skill-item-generator.md) |
| Add, read, or move skill data | [`.agents/architecture/pdc-storage.md`](.agents/architecture/pdc-storage.md), [`.agents/knowledge/skill-item-pdc.md`](.agents/knowledge/skill-item-pdc.md) |
| Import a type into `api` or `common` | [`.agents/architecture/module-isolation.md`](.agents/architecture/module-isolation.md) |
| Touch scheduling, threads, or the game thread | [`.agents/performance/async-first-policy.md`](.agents/performance/async-first-policy.md), [`.agents/knowledge/folia-threading-model.md`](.agents/knowledge/folia-threading-model.md) |
| Read the holder's profession or gate a skill on it | [`.agents/knowledge/profession-restriction.md`](.agents/knowledge/profession-restriction.md), [`.agents/ethics/safe-degradation.md`](.agents/ethics/safe-degradation.md) |
| Call into MythicMobs | [`.agents/knowledge/mythicmobs-integration.md`](.agents/knowledge/mythicmobs-integration.md) |
| Read data an item carries | [`.agents/security/pdc-tampering.md`](.agents/security/pdc-tampering.md) |
| Change a dependency or the build | [`.agents/dependencies/gradle-multi-project-rules.md`](.agents/dependencies/gradle-multi-project-rules.md), [`.agents/dependencies/hard-dependencies.md`](.agents/dependencies/hard-dependencies.md) |
| Publish or export a jar | [`.agents/deploy/github-packages-publishing.md`](.agents/deploy/github-packages-publishing.md), [`.agents/deploy/engine-jar-export.md`](.agents/deploy/engine-jar-export.md) |

## Reading order

1. Read `AGENTS.md`.
2. Resolve the shared set per the bootstrap above.
3. Read [`.agents/index/root-index.md`](.agents/index/root-index.md) — and nothing else at
   this stage.
4. From its routing table, pick the ONE index whose scope matches the task, and read that
   index.
5. If that index delegates to a child index, follow the one branch that matches.
6. Only then open the specific file(s) you need.

## Routing protocol

Route by reading index tables, not by reading files.

* Do NOT load every index.
* Do NOT bulk-scan either set to build a registry — `agents://manifest.json` already is
  one.
* Do NOT read an instruction body until that instruction has been selected.

Each index row's purpose text is what you route on; the file body is what you load after
choosing. The standing exception is
[`.agents/index/memory-index.md`](.agents/index/memory-index.md), read every session
because continuity depends on it.

## Iron rule

* `AGENTS.md` and `README.md` are overviews and must never carry detailed rules or
  documentation.
* [`.agents/index/root-index.md`](.agents/index/root-index.md) is a **router only**. It
  lists other indexes. It must never contain rules, documentation, prose, or direct links
  to leaf content.
* Each index owns exactly one scope and writes outside it never.
* **Local carries only what is local.** A convention true for more than this repository
  belongs in the shared set — propose it there, do not copy it here.
* `wiki/` is for humans, `.agents/wiki/` is for agents, and neither duplicates the other.
* **One subject per file.** A cross-cutting rule gets its own file and is linked, not
  pasted into a file about something else.
* An index never teaches. The moment it explains something, that content belongs in a real
  file.

## Placement

* Local instructions → `.agents/{folder}/{file}.md`
* Human documentation → `wiki/{folder}/{file-name}.md`
* Agent knowledge → `.agents/wiki/{type}/{file-name}.md`
* Memory → `.agents/memory/{type}/{file-name}.md`
* Indexes → `.agents/index/{scope}-index.md`
* Anything universal → the shared set, proposed there and never copied here

No `INDEX.md`, anywhere, ever. Placement authority: `agents://rules/directories.md`.

## Discovery Protocol

Source of truth: `agents://rules/discovery-protocol.md`.

```
## Discovery Protocol

While working, if you notice an instruction worth adding — a new rule, or new
content for an existing instruction file — do NOT create or edit it yourself.
Collect the findings, and when the task is done present them to the user:

* one finding per message block, each in its own code block;
* state the target set — `local` (this repository) or `shared` (the organization's
  instruction set served by the `lxagents-agents-base` connector);
* include the proposed file path, `name`, `description`, and the full proposed
  body;
* explain in one line why it is worth adding.

Then let the user select which findings to apply. Create only the selected ones.
Never batch-apply, never apply silently. A `shared` finding is never written from a
consuming repository — it is reported so it can be raised against the shared set.

**Scope of this gate:** it covers instruction files in either set. Documentation
pages under `wiki/` and `.agents/wiki/` may be written when the facts are real and
verified. Memory under `.agents/memory/` is written freely and automatically — see
`memory-policy.md`.
```

## Version rule

Never change the project version without explicit user approval — see
`agents://rules/versioning.md`. This includes creating a new
`wiki/logs/{Major}/{Minor}/{Patch}/` directory, which is itself a version claim.

## No session links

Never write a link or identifier pointing at an assistant or tool session into a file,
commit message, commit trailer, branch name, tag, pull request, or comment. If your tooling
appends one by default, strip it before committing or posting — see
`agents://rules/no-session-links.md`.
