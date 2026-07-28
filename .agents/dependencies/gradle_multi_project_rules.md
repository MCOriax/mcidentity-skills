---
name: gradle-multi-project-rules
description: Dependency scoping and shading rules for the Gradle multi-project build.
---

# Dependencies: Gradle Multi-Project Rules

## Scoping

* Platform APIs (`spigot-api`, `paper-api`, `folia-api`) are always
  `compileOnly`. The server provides them.
* MythicMobs (`io.lumine:Mythic-Dist`) is always `compileOnly`. It is a hard
  runtime dependency declared in `plugin.yml`, and the server always provides
  its own copy — bundling it would load a second, conflicting MythicMobs.
* `api`, `common`, and `bukkit` are `compileOnly` inside each `platforms:*`
  module. They are shaded exactly once, by the engine jar, so bundling them
  again would put duplicate classes in the universal jar.

## Shading

* Only `platforms:engine` produces a distributable artifact. The three platform
  modules disable their thin jar and emit a shadowJar that the engine bundles.
* The engine keeps only its own `plugin.yml` and excludes every copy pulled in
  from a bundled platform jar.

## Versions

* Keep every module on the same version of a shared dependency. A version bump
  is a repository-wide change, not a per-module one.
* Prefer the newest published release of each dependency, and keep the Gradle
  wrapper and the Shadow plugin current with it.
* Never add a database driver, an ORM, or a serialization framework — this
  repository stores nothing outside the item PDC.
