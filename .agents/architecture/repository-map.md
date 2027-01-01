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
  - bukkit/
updated: 2026-12-26
---

# Repository Map

Where each class lives, the runtime entry points and the tests. Human narrative: `wiki/information/architecture.md`.

## Modules

| Module | Holds |
|---|---|
| `api` | `IdentitySkill`, `ProfessionSource`, `SkillAccessPolicy`, `db/IMCIdentitySkillDB`, and the models `SkillData`, `SkillAccess`, `SkillAccessResult`, `EquipResult`, `ActiveProfession`. |
| `common` | `MCIdentitySkillsProvider`, `SkillServer`, `SkillHandlers`, `SkillCooldowns`, `EquippedSkillReader`, `ProfessionMatcher`, `DefaultSkillAccessPolicy`, `SkillKeys`, `SkillItemSeal`, `SkillItemKeySource`, `SkillStorageFactory`, the backends under `db/` and `central/MCIdentitySkillCentralServer`. |
| `tools` | MCAgents AI tools `GetMyEquippedSkillsTool` and `GetMySkillCooldownsTool` on `OwnSkillsTool`, and the `SkillToolPort` they read through. Shaded, not published. |
| `bukkit` | `MCIdentitySkillsLifecycle`, `MCIdentitySkillService`, `BukkitSkillServer`, `SkillItemFactory`, `SkillEquipService`, `EquippedSkillCodes`, `commands/` (`MCIdentitySkillCommand` and `subcommands/`), `gui/` (`SkillMenu`, `SkillGuiLayout`), `listeners/`, `event/`, `pdc/` (`SkillItemKeys`, `SkillItemCodec`), `mythic/MythicSkillCaster`, `util/` (`StoredSkillItem`, `SkillMessages`, `EquipResultMessages`), `bridge/mcagents/BukkitSkillToolPort`. Holds `plugin.yml` and the setting defaults (`DefaultSettings`), and builds the server jar. |

Build and test commands are in [Build and Test MCIdentitySkills](../skills/build-and-test/SKILL.md). Every build needs `GITHUB_ACTOR` and `GITHUB_TOKEN` ([[gradle-multi-project-rules]]).

## Entry points

* Runtime: `MCIdentitySkillsPlugin`, the `main` in
  `bukkit/src/main/resources/plugin.yml`.
* Other plugins: `MCIdentitySkillsProvider` from the services manager; their how-tos are in `skills/`.
* Command: `/skill` opens the menu; admins use `info`, `equip`, `give` and `clear`. Nodes
  under `mcoriax.mcidentity.skill.*`.
* AI tools: `get_my_equipped_skills`, `get_my_skill_cooldowns`.
* Config: setting blocks `database`, `central_server` and `skill_items`.

## Tests

JUnit 5, run by `./gradlew build`: `api` (`SkillDataTest`), `common` (`ProfessionMatcherTest`,
`DefaultSkillAccessPolicyTest`, `SkillKeysTest`, `SkillHandlersTest`, `ProviderIsAnApiFileTest`, `SQLiteSkillRoundTripTest`,
`MCIdentitySkillCentralServerTest`), `tools` (`SkillToolsTest`, `ToolPermissionTest`),
`bukkit` (custom skill use, equip service, GUI layout, codec, command, tab completer, listener, caster,
`PluginDescriptorTest` and `PluginLinkingTest`). Human-facing test guide: `wiki/guides/testing.md`.
