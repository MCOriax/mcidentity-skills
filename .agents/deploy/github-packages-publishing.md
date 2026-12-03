---
name: GitHub Packages Publishing
description: Which MCIdentitySkill modules publish to GitHub Packages, under which coordinates, and how a publish is triggered.
---

# GitHub Packages Publishing

* Published modules: `api`, `common` and `bukkit`, under group `io.github.mcoriax` at
  `project-version` from `gradle.properties`. `tools` and the platform modules are shaded
  into the plugin jar and never published ([`engine-jar-export.md`](engine-jar-export.md)).
* Repository, POM metadata and credentials come from the `io.github.mcengine.build-logic`
  convention plugin; the target is `https://maven.pkg.github.com/MCOriax/mcidentity-skill`.
* Locally: `./gradlew publish` with `GITHUB_ACTOR` and `GITHUB_TOKEN` (`write:packages`).
* In CI: `.github/workflows/publish.yml` calls the `MCEngine/actions` publish workflow when
  a `release/*` pull request merges into `master`, or on manual dispatch;
  `.github/workflows/release.yml` then creates the GitHub release.
* MythicMobs, the platform APIs and the MCIdentity artifacts are `compileOnly` and never
  bundled into a published jar.
