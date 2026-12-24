---
name: Gradle Build Rules
description: The MCIdentitySkills module list, dependency scopes, repositories, and shading rules the Gradle build relies on.
tags:
  - agents/domain
  - area/build
related:
  - "[[engine-jar-export]]"
source-paths:
  - build.gradle
  - settings.gradle
  - gradle.properties
updated: 2026-12-22
---

# Gradle Build Rules

## Modules

`settings.gradle` includes five: `api`, `common`, `tools`, `bukkit` and `platforms:engine`.
`api` and `platforms:engine` need no build file of their own.

## Build logic

* The root `build.gradle` applies the `io.github.mcengine.build-logic` convention plugin and
  sets `pluginName`. The plugin supplies group and version from `gradle.properties`, the
  Java 25 toolchain, UTF-8, JUnit, the server APIs, the dependencies between modules,
  GitHub Packages publishing, the `plugin.yml` placeholders and the shaded jar. A module
  build file holds only what the plugin does not supply.
* The foojay resolver in `settings.gradle` downloads the JDK, so `--offline` fails on a cold
  cache.
* Configuration cache, parallel execution and build cache are on in `gradle.properties`.

## Repositories and credentials

`packageRepositories` adds the GitHub Packages registries of `MCOriax/mcidentity` and
`MCEngine/plugin-libs`, which read `GITHUB_ACTOR` and `GITHUB_TOKEN`, so every build needs them. MythicMobs
(`io.lumine:Mythic-Dist`) comes from the Lumine repository declared in `bukkit`.

## Scoping

* Server APIs, MythicMobs, the MCLibs and the MCIdentity artifacts are always `compileOnly`; the
  server provides them. Bundling MythicMobs would load a second, conflicting copy.
  `compileOnly` dependencies are on the test classpath too.
* Database drivers are `compileOnly`, at the version MCLibs lists: MCLibs provides them, and
  this `plugin.yml` has no `libraries` block.
* `platforms:engine` shades `api`, `common`, `tools` and `bukkit`, and nothing else.
