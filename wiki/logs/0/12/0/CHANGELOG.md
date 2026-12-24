# Changelog — 0.12.0

**Released:** 2026-12-24

Other plugins can now add their own identity skills, and use everything this plugin does through
one class.

## Added

- Custom skills: a plugin registers an `IdentitySkill` with an id, and a skill item with that skill
  code runs it instead of a MythicMobs skill. The profession and cooldown checks are the same.
  MythicMobs is not needed for them.
- `MCIdentitySkillsProvider`, the whole API, in Bukkit's services manager: register skills, check
  access, read and equip skills, create skill items and read cooldowns.
- Skills for developers of other plugins under `skills/`.

## Changed

- MCIdentity 7.0.0 or newer is required.
- Item cooldowns ignore the letter case of the skill code.
- For developers: the Java package is `io.github.mcoriax.mcidentityskills`. `EquipResult` is now in
  `api.model`, `SkillCooldowns` in `common`, and `CreateSkillItem` is gone.

## Upgrading

- On a server, update MCIdentity to 7.0.0 and replace the jar. Skill items, equipped skills,
  commands, permissions and settings stay the same.
- In code, change the package name in your imports.
