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
MCIdentity plugin. Every skill item carries its own data in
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
| `api` | Root contracts: `ProfessionSource` (the one thing read from the core plugin) and `SkillAccessPolicy` (the restriction decision). |
| `api/model` | Domain model types: `SkillData` (what an item stores), `SkillAccess`, and `SkillAccessResult`. |

Tests live under `api/src/test/java` and cover the self-validating `SkillData`
record.

### `common` — [`common/`](common/)

Cross platform skill logic in pure Java. There is no data layer: this module
holds the profession matching and access decision rules, and nothing is
persisted anywhere.

| Package | Purpose |
|---|---|
| `common` | `SkillKeys` (the allow-list of persistent data key names), `ProfessionMatcher` (case-insensitive, otherwise exact matching), and `DefaultSkillAccessPolicy` (the profession restriction, and the only place it is decided). |

Tests live under `common/src/test/java` and cover the matcher, the key
allow-list, and every allow and deny path of the policy.

### `bukkit` — [`bukkit/`](bukkit/)

Shared Bukkit platform core reused by every platform entry point.

| Package | Purpose |
|---|---|
| `bukkit` | `AbstractMCIdentitySkillPlugin` (the shared enable/disable lifecycle, config loading, and hard dependency verification) and `MCIdentitySkillService`, the runtime facade sequencing read, check, event, and cast. |
| `bukkit/pdc` | `SkillItemKeys` (every namespaced key, declared once) and `SkillItemCodec`, which reads and writes skill data on an `ItemStack`. This is the whole storage layer. |
| `bukkit/identity` | `MCIdentityProfessionSource`, binding the pure `ProfessionSource` contract to the live MCIdentity plugin. |
| `bukkit/mythic` | `MythicSkillCaster`, the single point where this plugin talks to MythicMobs. |
| `bukkit/listeners` | `SkillEquipListener` and `SkillUseListener`, which apply the restriction on equip and on use, `SkillPlaceListener`, which refuses to let a skill item be placed as a block, and `SkillGuiListener`, which cancels every menu click and is where a player equips. |
| `bukkit/gui` | `SkillGuiLayout` (the slot map, written down once) and `OpenSkillGui`, which renders the menu. The menu is the player's whole surface. |
| `bukkit/permission` | `Permissions`, every node declared once. Exactly one node is player facing; the rest are administrative. |
| `bukkit/commands`, `bukkit/commands/utils` | The `/skill` command executor and its per subcommand helpers. A bare `/skill` opens the menu; every subcommand is administrative. |
| `bukkit/tabcompleter` | Tab completion for `/skill`, offered to administrators only. |
| `bukkit/event` | Custom Bukkit events (`MCIdentitySkill*Event`) fired for third party plugins. |
| `bukkit/scheduler` | The `PlatformScheduler` abstraction, `Schedulers` registry, and the Bukkit implementation. |
| `bukkit/util` | `Messages` (player facing text and item value sanitising) and `SkillCooldowns` (the in-memory re-use guard). |

Tests live under `bukkit/src/test/java` and cover the codec round trip and its
handling of malformed and crafted item data, the menu slot layout, the place
refusal, and the equip rules.

### Platform entry points — [`platforms/`](platforms/)

Each module supplies a concrete plugin entry extending the bukkit core, plus its
`plugin.yml` and `config.yml`.

| Module | Path | Purpose |
|---|---|---|
| `platforms:spigotmc` | [`platforms/spigotmc/`](platforms/spigotmc/) | SpigotMC entry point (`spigotmc` package) and resources. Its tests also assert the permission defaults of every platform's `plugin.yml`. |
| `platforms:papermc` | [`platforms/papermc/`](platforms/papermc/) | PaperMC entry point (`papermc` package) and resources. |
| `platforms:foliamc` | [`platforms/foliamc/`](platforms/foliamc/) | Folia entry point (`foliamc` package), its regionized scheduler under `foliamc/scheduler`, and resources. |
| `platforms:engine` | [`platforms/engine/`](platforms/engine/) | Universal entry point (`engine` package). `MCIdentitySkillEnginePlugin` detects the running server at enable time and installs the matching scheduler, so a single shaded jar supports SpigotMC, PaperMC, and Folia. Bundles the other three platform modules and carries only its own `plugin.yml`. |

## Documentation

| Directory / File | Purpose |
|---|---|
| [`wiki/`](wiki/) | Human facing documentation root directory. |
| [`wiki/requirements.md`](wiki/requirements.md) | What the plugin must do, and what is out of scope. |
| [`wiki/system.md`](wiki/system.md) | Module layout, the PDC storage architecture, and integration boundaries. |
| [`wiki/pdc.md`](wiki/pdc.md) | Every persistent data key written onto a skill item. |
| [`wiki/database.md`](wiki/database.md) | The equipped-skill table, why the item is stored whole, and why an equipped skill is permanent. |
| [`wiki/professions.md`](wiki/professions.md) | How the profession restriction is matched and enforced. |
| [`wiki/mythicmobs.md`](wiki/mythicmobs.md) | The MythicMobs boundary and failure behaviour. |
| [`wiki/commands.md`](wiki/commands.md) | Command usage and permissions. |
| [`wiki/api.md`](wiki/api.md) | Published artifacts and the developer API contract. |
| [`wiki/installation.md`](wiki/installation.md) | Server requirements, installing, and building from source. |
| [`wiki/environment.md`](wiki/environment.md) | Configuration file and build environment variables. |
| [`wiki/testing.md`](wiki/testing.md) | Running the unit test suite and what each module covers. |
