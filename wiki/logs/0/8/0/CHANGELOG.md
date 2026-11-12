# Changelog — 0.8.0

**Released:** 2026-11-12

A minor release. Every MCIdentitySkill AI tool names a permission node, so MCAgents 6.9.0 and
later only offer a player the tools they may use and no tokens go on the rest.

## Added

- `PluginTool#getPermission()`, answered to MCAgents through the tool adapter (#43).
- `mcoriax.mcidentity.skill.tool.get_my_equipped_skills` (`default: true`) for `get_my_equipped_skills` (#43).
- `mcoriax.mcidentity.skill.tool.get_my_skill_cooldowns` (`default: true`) for `get_my_skill_cooldowns` (#43).

## Upgrading

Drop in the new jar. Players keep the tools they have today; deny a node to hide one.
Older MCAgents versions ignore the nodes.
