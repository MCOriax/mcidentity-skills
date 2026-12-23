---
name: Repository Map
description: Orientation for MCIdentitySkills, covering the modules, where the main classes live, the commands, the entry points and the tests.
tags:
  - agents/domain
  - area/architecture
related:
  - "[Build and Test MCIdentitySkills](../skills/build-and-test/SKILL.md)"
source-paths:
  - settings.gradle
  - platforms/
updated: 2026-12-22
---

# Repository Map

Where each class lives, the runtime entry points and the tests. Human narrative: `wiki/information/architecture.md`.

## Modules

| Module | Holds |
|---|---|
| `api` | `ProfessionSource`, `SkillAccessPolicy`, `db/IMCIdentitySkillDB`, and the models `SkillData`, `SkillAccess`, `SkillAccessResult`, `ActiveProfession`. |
| `common` | `ProfessionMatcher`, `DefaultSkillAccessPolicy`, `SkillKeys`, `SkillStorageFactory`, the backends under `db/` and `central/MCIdentitySkillCentralServer`. |
| `tools` | MCAgents AI tools `GetMyEquippedSkillsTool` and `GetMySkillCooldownsTool` on `OwnSkillsTool`, and the `SkillToolPort` they read through. Shaded, not published. |
| `bukkit` | `MCIdentitySkillsPlugin`, `MCIdentitySkillService`, `SkillEquipService`, `EquippedSkillCodes`, `commands/` (`MCIdentitySkillCommand` and `subcommands/`), `gui/` (`SkillMenu`, `SkillGuiLayout`), `listeners/`, `event/`, `pdc/` (`SkillItemKeys`, `SkillItemCodec`), `mythic/MythicSkillCaster`, `util/` (`ItemStackSerializer`, `SkillCooldowns`, `SkillMessages`, `EquipResultMessages`), `bridge/mcagents/BukkitSkillToolPort`. |
| `platforms:engine` | `plugin.yml`, `config.yml` and the universal jar. No Java. |

Build and test commands are in [Build and Test MCIdentitySkills](../skills/build-and-test/SKILL.md). Every build needs `GITHUB_ACTOR` and `GITHUB_TOKEN` ([[gradle-multi-project-rules]]).

## Entry points

* Runtime: `MCIdentitySkillsPlugin`, the `main` in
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
`PluginDescriptorTest` and `PluginLinkingTest`). Human-facing test guide: `wiki/guides/testing.md`.
