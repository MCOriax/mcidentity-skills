---
name: Verification Gates
description: The checks an MCIdentitySkill change must pass locally, and what the GitHub workflows actually run.
tags:
  - agents/domain
  - area/ci
related:
  - "[[publish-release]]"
source-paths:
  - .github/workflows/
updated: 2026-12-05
---

# Verification Gates

## What GitHub runs

`.github/workflows/` holds only `publish.yml` and `release.yml`, callers of the shared
`MCEngine/actions` workflows
([[publish-release]]). No
workflow builds or tests a pull request, so the gates below are run locally.

## Gates

1. **Build.** `./gradlew build` succeeds, including the engine's shaded jar.
2. **Tests.** The suites in `api`, `common`, `tools`, `bukkit` and the platform modules
   pass. A restriction-logic or equip-rule change ships with a test that fails without it.
3. **Shading.** The engine jar carries a single `plugin.yml` and none of the compile-only
   dependencies ([[engine-jar-export]]).
4. **Docs.** The affected `wiki/` page and any `.agents/` file the change makes inaccurate are updated ([[maintain-agent-docs]]).

No database service is needed: `SQLiteSkillRoundTripTest` runs against a temporary file
and the central backend is tested against a local stub. MythicMobs resolves at build time
as a compile-only dependency; no installation is needed.
