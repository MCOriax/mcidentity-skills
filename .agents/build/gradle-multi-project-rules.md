---
name: Gradle Build Rules
description: The MCIdentitySkill module list, dependency scopes, repositories, and shading rules the Gradle build relies on.
tags:
  - agents/domain
  - area/build
related:
  - "[[engine-jar-export]]"
source-paths:
  - build.gradle
  - settings.gradle
  - gradle.properties
updated: 2026-12-05
---

# Gradle Build Rules

## Modules

`settings.gradle` includes eight: `api`, `common`, `tools`, `bukkit`,
`platforms:foliamc`, `platforms:papermc`, `platforms:spigotmc`, `platforms:engine`.

## Build logic

* The root `build.gradle` applies the `io.github.mcengine.build-logic` convention plugin
  (group and version from `gradle.properties`, Java 25 toolchain, UTF-8, GitHub Packages
  publishing, Shadow) and pins `com.gradleup.shadow` 9.6.1. The foojay resolver in
  `settings.gradle` downloads the JDK, so `--offline` fails on a cold cache.
* Configuration cache, parallel execution and build cache are on in `gradle.properties`.

## Repositories and credentials

The convention plugin resolves from GitHub Packages (`MCEngine/gradle-plugin`), and the root
build adds `MCOriax/mcidentity` restricted to `mcidentity-common` and `mcidentity-bukkit`.
Both read `GITHUB_ACTOR` and `GITHUB_TOKEN`, so every build needs them. MythicMobs
(`io.lumine:Mythic-Dist`) comes from the Lumine repository declared in `bukkit`; platform
APIs from the SpigotMC and PaperMC repositories.

## Scoping

* Platform APIs, MythicMobs and the MCIdentity artifacts are always `compileOnly`; the
  server provides them. Bundling MythicMobs would load a second, conflicting copy.
* Database drivers are `compileOnly` and listed under `libraries` in `plugin.yml`.
* `api`, `common` and `bukkit` are `compileOnly` inside each `platforms:*` module and
  shaded exactly once, by `platforms:engine`, which also bundles `tools`.

## Shading

* Only `platforms:engine` produces a distributable artifact. The platform modules disable
  their thin jar and emit a shadow jar that the engine bundles.
* The engine keeps only its own `plugin.yml` and excludes every copy from a bundled jar.
