---
name: Repository Map
description: Orientation for MCIdentitySkill, covering the modules, where the main classes live, the commands, the entry points and the tests.
---

# Repository Map

The "where is what" page. The narrative for humans is
[`../../../wiki/information/architecture.md`](../../../wiki/information/architecture.md).

## What this is

MCIdentitySkill, an add-on to the core [MCIdentity](https://github.com/MCOriax/mcidentity)
plugin: profession-restricted skill items that cast MythicMobs skills, plus ten permanent
equip slots per player, on SpigotMC, PaperMC and Folia from one universal jar. Remote
`MCOriax/mcidentity-skill`, default branch `master`, group `io.github.mcoriax`, Java 25.

## Modules

| Module | Holds |
|---|---|
| `api` | `ProfessionSource`, `SkillAccessPolicy`, `db/IMCIdentitySkillDB`, and the models `SkillData`, `SkillType`, `SkillAccess`, `SkillAccessResult`, `ActiveProfession`. |
| `common` | `ProfessionMatcher`, `DefaultSkillAccessPolicy`, `SkillKeys`, `MCIdentitySkillStorageManager` and `MCIdentitySkillStorageProvider`, the backends under `db/` and `central/MCIdentitySkillCentralServer`. |
| `tools` | MCAgents AI tools `GetMyEquippedSkillsTool` and `GetMySkillCooldownsTool`, with the reflective `MCAgentsToolAdapter`. Shaded, not published. |
| `bukkit` | `AbstractMCIdentitySkillPlugin`, `HardDependencies`, `MCIdentitySkillService`, `SkillEquipService`, `EquippedSkillCodes`, `commands/` (`MCIdentitySkillCommand` and `subcommands/`), `gui/`, `listeners/`, `event/`, `pdc/` (`SkillItemKeys`, `SkillItemCodec`), `mythic/MythicSkillCaster`, `identity/MCIdentityProfessionSource`, `config/`, `scheduler/Schedulers`, `util/` (`ItemStackSerializer`, `SkillCooldowns`, `EquipResultMessages`), `bridge/mcagents/`. |
| `platforms:spigotmc`, `platforms:papermc` | `MCIdentitySkillPlugin` entry point. |
| `platforms:foliamc` | Entry point plus `scheduler/FoliaPlatformScheduler`. |
| `platforms:engine` | `MCIdentitySkillEnginePlugin` and `EngineSchedulers`: the universal jar. |

## Commands

| Command | Purpose |
|---|---|
| `./gradlew build` | Compile every module, run the tests, shade and export the jar. |
| `./gradlew :common:test` | Logic and storage tests only. |
| `./gradlew :platforms:engine:shadowJar` | Build the universal jar. |
| `./gradlew publish` | Publish `api`, `common` and `bukkit`. |

Every build needs `GITHUB_ACTOR` and `GITHUB_TOKEN`
([`../../dependencies/gradle-multi-project-rules.md`](../../dependencies/gradle-multi-project-rules.md)).

## Entry points

* Runtime: `MCIdentitySkillEnginePlugin`, the `main` in
  `platforms/engine/src/main/resources/plugin.yml`.
* Command: `/skill` opens the menu; admins use `info`, `equip`, `give` and `clear`. Nodes
  under `mcoriax.mcidentity.skill.*`.
* AI tools: `get_my_equipped_skills`, `get_my_skill_cooldowns`.
* Config: `config.yml` blocks `database`, `central_server` and `agents`.

## Tests

JUnit 5, run by `./gradlew build`: `api` (`SkillDataTest`), `common` (`ProfessionMatcherTest`,
`DefaultSkillAccessPolicyTest`, `SkillKeysTest`, `SQLiteSkillRoundTripTest`,
`MCIdentitySkillCentralServerTest`), `tools` (`SkillToolsTest`, `ToolPermissionTest`),
`bukkit` (equip service, GUI layout, codec, command, tab completer, listener, caster,
config and `SharedSchedulerTest`), a structure test per platform, `PluginDescriptorTest`
and `EnginePluginLinkingTest`. Human-facing instructions:
[`../../../wiki/guides/testing.md`](../../../wiki/guides/testing.md).
