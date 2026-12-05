---
name: Build and Test MCIdentitySkill
description: Build every module, run the tests and build the universal jar with the committed Gradle wrapper. Use before reporting any code change complete.
tags:
  - agents/skill
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
  - "[[engine-jar-export]]"
  - "[[ci-pipeline]]"
updated: 2026-12-05
---

# Build and Test MCIdentitySkill

Compiles all eight modules, runs the JUnit 5 suites and produces the engine jar.

## When to Use

- After any change under `api/`, `common/`, `tools/`, `bukkit/` or `platforms/`.
- Before opening a pull request that changes code.

## Prerequisites

- The committed wrapper `./gradlew`; never a system `gradle`.
- `GITHUB_ACTOR` and `GITHUB_TOKEN` exported, because the build resolves the convention plugin and the `mcidentity-common` and `mcidentity-bukkit` artifacts from GitHub Packages ([[gradle-multi-project-rules]]).
- Network access for the foojay JDK resolver on a cold cache; `--offline` fails.

## Steps

1. Build and test everything. The engine `shadowJar` runs as part of `build`, and `exportJar` is finalized after it.
   ```bash
   ./gradlew build
   ```
2. For logic and storage tests only:
   ```bash
   ./gradlew :common:test
   ```
3. To build only the universal jar:
   ```bash
   ./gradlew :platforms:engine:shadowJar
   ```

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`.
- The jar checks in [[engine-jar-export]] hold.
- The suites that run are listed in [[repository-map]].

## Troubleshooting

> [!failure] Dependency resolution returns 401 or 403
> `GITHUB_ACTOR` or `GITHUB_TOKEN` is missing, or the token lacks `read:packages`. Export both and rerun.

## Related

- [[ci-pipeline|Verification Gates]]
