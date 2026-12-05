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
updated: 2026-12-05
---

# Skill Provider Contract

The `api` module is what integrating plugins compile against. Treat it as a
published surface.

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
* A change here updates `wiki/reference/api.md` in
  the same commit.
