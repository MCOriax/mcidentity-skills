---
name: Skill Provider Contract
description: Design standards for the public contracts other plugins compile against.
tags:
  - agents/domain
  - area/api
related:
  - "[[module-isolation]]"
source-paths:
  - api/
  - common/
updated: 2026-12-24
---

# Skill Provider Contract

Other plugins get `common/.../MCIdentitySkillsProvider` from Bukkit's services manager. It is
the only place an API function is declared and documented. `api` holds the models and the
contracts more than one class implements (`IdentitySkill`, `ProfessionSource`,
`SkillAccessPolicy`, `IMCIdentitySkillDB`). Treat all of it as a published surface.

## The provider

* Each function has at most one guard and one call. No loop, stream, cache, lock, logging or
  scheduling; `ProviderIsAnApiFileTest` reads the source and fails on them.
* Server work goes through `common/SkillServer`, implemented by `bukkit/BukkitSkillServer` on the
  player's thread.
* Custom skills live in `common/SkillHandlers`: ids ignore case, the first registration wins, and
  anything a handler throws is logged and counts as "not cast".

## Standards

* **Pure Java.** No Bukkit, Folia, or MythicMobs types cross this boundary. An
  integrator must be able to reason about a skill without a server running.
* **Records for data, interfaces for behaviour.** Skill data is an immutable
  record; the profession lookup and the access decision are interfaces so they
  can be substituted in tests.
* **Explicit outcomes.** An access check returns a result describing *why* it
  denied — which profession the item requires and which one the player has —
  never a bare boolean. Callers need the reason to build a message.
* **Optional over null.** Absent data is `Optional.empty()`, never `null`.

## Compatibility

* Adding a method to a published interface is a breaking change for
  implementors. Prefer a default method, or a new interface.
* Renaming a record component changes the accessor name and breaks callers.
  Treat the shape of `SkillData` as stable once released.
* A change here updates `wiki/reference/api.md` and the `skills/` file that shows the function,
  in the same commit.
