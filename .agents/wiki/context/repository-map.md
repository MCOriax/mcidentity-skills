---
name: agent-wiki-context-repository-map
description: Orientation for an agent working in MCIdentitySkill — module layout, commands, entry points, generated paths, and gotchas.
---

# Repository Map

Read this before touching anything. It says what lives where and what will bite you. The
facts a human contributor needs live in
[`../../../wiki/information/architecture.md`](../../../wiki/information/architecture.md);
this page is the agent's operating view and links out rather than restating.

## What this repository is

**MCIdentitySkill** — a Gradle multi-project Java 25 plugin shipping profession-restricted
skill items across SpigotMC, PaperMC, and Folia from one universal shaded jar. It is an
**add-on** to the core [MCIdentity](https://github.com/MCOriax/mcidentity) plugin, not a
fork of it.

The shared instruction set resolves through the `lxagents-agents-base` connector; this
repository carries only what is its own.

## Module layout

| Module | Holds | Constraint |
|---|---|---|
| `api` | Published contracts — `SkillType`, `SkillData`, `SkillAccess`, `ProfessionSource`, `IMCIdentitySkillDB`. | Pure Java. No platform type, no MythicMobs type. |
| `common` | Platform-independent logic and the persistence backends under `common/…/db/`. | Pure Java. Same import ban as `api`. |
| `bukkit` | Everything touching the server API — listeners, GUI, PDC codec, commands, scheduler registry. | Platform types live here, not below. |
| `platforms:spigotmc`, `platforms:papermc`, `platforms:foliamc` | Per-platform entry points. | Folia supplies its own scheduler; Spigot and Paper use the core's. |
| `platforms:engine` | The universal shaded jar that ships. | Produces and exports the artifact. |

Declared in `settings.gradle`. Package root is
`io.github.mcoriax.mcidentityskill.{module}`.

## Commands

| Command | Purpose |
|---|---|
| `./gradlew build` | Compile every module and run the full test suite — 31 tasks. |
| `./gradlew :common:test` | Data-layer tests only. |
| `./gradlew :platforms:engine:shadowJar` | Build the universal shaded jar. |
| `./gradlew :platforms:engine:exportJar` | Export `MCIdentitySkill-{version}.jar` to the root `build/` directory. |

The Gradle wrapper is committed. **Never invoke a system-installed `gradle`.**

## Generated paths — leave alone

`build/` at the root and in every module, and `.gradle/`. Both are gitignored. The
exported jar lands in the root `build/` directory and is a build product, never committed.

## Gotchas

* **`--offline` does not work.** `settings.gradle` applies the `foojay-resolver-convention`
  plugin, which must be resolved from the plugin portal on a cold cache. A build that fails
  on that plugin is a network problem, not a code problem.
* **Java 25 toolchain**, set in `build.gradle` via `JavaLanguageVersion.of(25)` and
  downloaded by Foojay. Do not lower it to make something compile.
* **Version lives in `gradle.properties`** as `project-version`, and is never changed
  without explicit user approval — `agents://rules/versioning.md`.
* **The storage boundary is narrow and easy to get wrong.** Equipped-slot assignments are
  persisted; a skill's own definition stays in the item's Persistent Data Container. See
  [`../../rules/repository.md`](../../rules/repository.md) before adding any database call.
* **Folia is region-threaded.** Item and inventory work routes through `PlatformScheduler`,
  never `Bukkit.getScheduler()`. See
  [`../../knowledge/folia-threading-model.md`](../../knowledge/folia-threading-model.md).
* **`SkillGuiLayoutTest` asserts menu positions literally**, so the menu cannot silently
  drift from MCIdentityRune's. A layout change is a deliberate test change.

## Entry points

Per-platform plugin classes under `platforms:*`, all extending
`AbstractMCIdentitySkillPlugin` in `bukkit`, which wires the plugin and delegates the
hard-dependency checks to `HardDependencies` and the `database` block to
`config.StorageSettingsReader`. The command surface is `MCIdentitySkillCommand`, a router
that checks each subcommand's node before calling its handler in `commands.subcommands`
(`MenuSubcommand`, `InfoSubcommand`, `EquipSubcommand`, `GiveSubcommand`,
`ClearSubcommand`); the menu click and `/skill equip` share `util.EquipResultMessages`.
`SkillEquipService` holds the equip rules and `EquippedSkillCodes` the skill-code
comparison they rely on. In `common.db`, `DatabaseTasks` is the worker pool every backend
shares and `StoredSkillType` the registry row they read back. The public integration
surface is the `api` module.
