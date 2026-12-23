---
name: publish-release
description: Publish the api, common and bukkit modules to GitHub Packages and create the GitHub release through a release branch. Use only when the owner approves a release.
metadata:
  tags: agents/skill area/release
  related: "ci-pipeline engine-jar-export repository-rules"
  updated: "2026-12-22"
---

# Publish a Release

Publishes the library modules and tags the version when a `release/*` pull request merges into `master`.

## When to Use

- The owner approved a release and the new `project-version`.

## Prerequisites

- Owner approval for the version change ([[repository-rules]]).
- A green `./gradlew build` ([Build and Test MCIdentitySkills](../build-and-test/SKILL.md)).

## Steps

1. Branch from `master` as `release/{version}`.
2. Set `project-version` in `gradle.properties`. Change no other version key.
3. Add the release notes under `wiki/logs/{Major}/{Minor}/{Patch}/CHANGELOG.md`, the layout used by existing versions.
4. Commit as `chore(release): release {version}` and open a pull request into `master`.
5. After the merge, `.github/workflows/publish.yml` calls the shared `MCEngine/actions` publish workflow, and `.github/workflows/release.yml` then creates the GitHub release.
6. To publish manually, use the `workflow_dispatch` trigger of the Publish workflow, or run locally with `GITHUB_ACTOR` and a `GITHUB_TOKEN` that can write packages:
   ```bash
   ./gradlew publish
   ```

## Verification

- The Publish and Release runs are green.
- Published modules are `api`, `common` and `bukkit` under group `io.github.mcoriax` at the `MCOriax/mcidentity-skills` package repository. `tools` and `platforms:engine` are never published ([[engine-jar-export]]).

## Troubleshooting

> [!failure] Release does not start
> Release runs after a successful Publish workflow run. Check the Publish run first ([[ci-pipeline]]).

## Related

- [[gradle-multi-project-rules|Gradle Build Rules]]
