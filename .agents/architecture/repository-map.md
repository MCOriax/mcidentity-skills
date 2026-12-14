---
name: Repository Map
description: Orientation for MCIdentitySkill, covering the modules, where the main classes live, the commands, the entry points and the tests.
tags:
  - agents/domain
  - area/architecture
related:
  - "[Build and Test MCIdentitySkill](../skills/build-and-test/SKILL.md)"
source-paths:
  - settings.gradle
  - platforms/
updated: 2026-12-05
---

# Repository Map

Where each class lives, the runtime entry points and the tests. Human narrative: `wiki/information/architecture.md`.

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

Build and test commands are in [Build and Test MCIdentitySkill](../skills/build-and-test/SKILL.md). Every build needs `GITHUB_ACTOR` and `GITHUB_TOKEN` ([[gradle-multi-project-rules]]).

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
and `EnginePluginLinkingTest`. Human-facing test guide: `wiki/guides/testing.md`.
