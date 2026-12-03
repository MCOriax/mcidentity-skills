---
name: Verification Gates
description: The checks an MCIdentitySkill change must pass locally, and what the GitHub workflows actually run.
---

# Verification Gates

## What GitHub runs

`.github/workflows/` holds only `publish.yml` and `release.yml`, callers of the shared
`MCEngine/actions` workflows
([`../deploy/github-packages-publishing.md`](../deploy/github-packages-publishing.md)). No
workflow builds or tests a pull request, so the gates below are run locally.

## Gates

1. **Build.** `./gradlew build` succeeds, including the engine's shaded jar.
2. **Tests.** The suites in `api`, `common`, `tools`, `bukkit` and the platform modules
   pass. A restriction-logic or equip-rule change ships with a test that fails without it.
3. **Shading.** The engine jar carries a single `plugin.yml` and none of the compile-only
   dependencies ([`../deploy/engine-jar-export.md`](../deploy/engine-jar-export.md)).
4. **Docs.** The affected `wiki/` page and any index for an added or removed agent file are
   updated.

No database service is needed: `SQLiteSkillRoundTripTest` runs against a temporary file
and the central backend is tested against a local stub. MythicMobs resolves at build time
as a compile-only dependency; no installation is needed.
