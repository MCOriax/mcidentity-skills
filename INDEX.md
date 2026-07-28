---
name: repository-index
description: Entry-point index of the MCIdentitySkill repository's source modules, documentation, and tooling.
---

# Repository Index

This file is the entry point for understanding the project structure. Agents
MUST read it first, and keep it updated whenever the structure or indexed
content of this repository changes. It reflects only the files and directories
that exist in this repository.

Agent rules are not kept in the root of this repository. They live in the
portable `.agents` instruction set used alongside it, indexed by
[`.agents/INDEX.md`](.agents/INDEX.md).

This repository is **MCIdentitySkill**, a standalone add-on to the core
MCIdentity plugin. It has **no database**: every skill item carries its data in
the `ItemStack` Persistent Data Container, and MythicMobs owns every skill
behaviour.

## Root Files

| Directory / File | Purpose |
|---|---|
| [`./`](./) | Repository root directory. |
| [`INDEX.md`](INDEX.md) | This project structure index. |
| [`README.md`](README.md) | Human facing project overview. |
| [`AGENTS.md`](AGENTS.md) | Universal entry point and reading order for agents. |
| [`.agents/`](.agents/) | Portable agent instruction set for this repository. |
| [`build.gradle`](build.gradle) | Root Gradle build: toolchain, group, version, and publishing. |
| [`settings.gradle`](settings.gradle) | Multi project module inclusion. |
| [`gradle.properties`](gradle.properties) | Project identity and the Semantic Version. |
| [`gradlew`](gradlew), [`gradlew.bat`](gradlew.bat), [`gradle/`](gradle/) | Gradle wrapper. |
| [`.gitattributes`](.gitattributes), [`.gitignore`](.gitignore) | Git configuration. |

## Source Modules

The build is a Gradle multi project defined in `settings.gradle`
(`rootProject.name = mcidentity-skill`). Pure Java modules (`api`, `common`)
never import a platform or MythicMobs type; platform code lives in `bukkit` and
the four `platforms:*` entry points. All packages sit under
`io.github.mcoriax.mcidentityskill`.

### `api` — [`api/`](api/)

Pure Java contracts: interfaces and models only, no implementation.

| Package | Purpose |
|---|---|
| `api` | Root contracts consumed by integrating plugins. |
| `api/model` | Domain model types describing a skill item and the outcome of a restriction check. |

### `common` — [`common/`](common/)

Cross platform skill logic in pure Java. There is no data layer: this module
holds the profession matching and access decision rules, and nothing is
persisted anywhere.

| Package | Purpose |
|---|---|
| `common` | Profession matching and the access policy applied before a skill item may be equipped or used. |

Tests live under `common/src/test/java`.

### `bukkit` — [`bukkit/`](bukkit/)

Shared Bukkit platform core reused by every platform entry point.

| Package | Purpose |
|---|---|
| `bukkit` | `AbstractMCIdentitySkillPlugin`, the shared enable/disable lifecycle, config loading, and hard dependency verification. |
| `bukkit/scheduler` | The `PlatformScheduler` abstraction, `Schedulers` registry, and the Bukkit implementation. |

### Platform entry points — [`platforms/`](platforms/)

Each module supplies a concrete plugin entry extending the bukkit core, plus its
`plugin.yml` and `config.yml`.

| Module | Path | Purpose |
|---|---|---|
| `platforms:spigotmc` | [`platforms/spigotmc/`](platforms/spigotmc/) | SpigotMC entry point (`spigotmc` package) and resources. |
| `platforms:papermc` | [`platforms/papermc/`](platforms/papermc/) | PaperMC entry point (`papermc` package) and resources. |
| `platforms:foliamc` | [`platforms/foliamc/`](platforms/foliamc/) | Folia entry point (`foliamc` package), its regionized scheduler under `foliamc/scheduler`, and resources. |
| `platforms:engine` | [`platforms/engine/`](platforms/engine/) | Universal entry point (`engine` package). `MCIdentitySkillEnginePlugin` detects the running server at enable time and installs the matching scheduler, so a single shaded jar supports SpigotMC, PaperMC, and Folia. Bundles the other three platform modules and carries only its own `plugin.yml`. |

## Documentation

| Directory / File | Purpose |
|---|---|
| [`wiki/`](wiki/) | Human facing documentation root directory. |
| [`wiki/requirements.md`](wiki/requirements.md) | What the plugin must do, and what is out of scope. |
| [`wiki/system.md`](wiki/system.md) | Module layout, the PDC storage architecture, and integration boundaries. |
| [`wiki/api.md`](wiki/api.md) | Published artifacts and the developer API contract. |
| [`wiki/installation.md`](wiki/installation.md) | Server requirements, installing, and building from source. |
| [`wiki/environment.md`](wiki/environment.md) | Configuration file and build environment variables. |
| [`wiki/testing.md`](wiki/testing.md) | Running the unit test suite and what each module covers. |
