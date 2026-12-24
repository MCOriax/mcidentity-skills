---
name: build-and-test
description: Build every module, run the tests and build the universal jar with the committed Gradle wrapper. Use before reporting any code change complete.
metadata:
  tags: agents/skill area/build
  related: "gradle-multi-project-rules engine-jar-export ci-pipeline"
  updated: "2026-12-24"
---

# Build and Test MCIdentitySkills

Compiles all five modules, runs the JUnit 5 suites and produces the engine jar.

## When to Use

- After any change under `api/`, `common/`, `tools/`, `bukkit/` or `platforms/`.
- Before opening a pull request that changes code.

## Prerequisites

- The committed wrapper `./gradlew`; never a system `gradle`.
- `GITHUB_ACTOR` and `GITHUB_TOKEN` exported, with `read:packages`, because the build resolves the MCIdentity and MCLibs artifacts from GitHub Packages.
- Network access for the foojay JDK resolver on a cold cache; `--offline` fails.

## Steps

1. Build and test everything. The engine `shadowJar` runs as part of `build`; the jar is in `platforms/engine/build/libs/`.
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
- `platforms/engine/build/libs/` holds one jar with `plugin.yml` and `config.yml` and the modules `api`, `common`, `tools` and `bukkit`, and no MCLibs or MCIdentity class.

## Troubleshooting

> [!failure] Dependency resolution returns 401 or 403
> `GITHUB_ACTOR` or `GITHUB_TOKEN` is missing, or the token lacks `read:packages`. Export both and rerun.

## Related

- `.agents/ci/ci-pipeline.md`
