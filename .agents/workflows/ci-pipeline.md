---
name: CI Pipeline
description: What continuous integration must verify for every change.
---

# Workflows: CI Pipeline

Every pull request must pass these gates.

## Gates

1. **Build.** `./gradlew build` succeeds on the Java 25 toolchain, including the
   engine module's shaded jar.
2. **Tests.** The unit suites in `common`, `bukkit`, and the platform modules
   pass. Restriction logic changes require a test that fails without them.
3. **Shading validation.** The engine jar carries a single `plugin.yml` and none
   of the compile-only dependencies.
4. **Docs.** `INDEX.md` and the affected `wiki/` pages were updated, and the
   version in `gradle.properties` was bumped.

## Notes

* No database service is needed by CI. The SQLite backend runs against a
  temporary file, so a workflow
  that provisions one is a sign something was copied from the core plugin.
* MythicMobs resolves from the Lumine repository at build time as a compile-only
  dependency; CI needs no MythicMobs installation.
