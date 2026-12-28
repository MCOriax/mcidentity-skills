# Changelog: 0.19.0

**Released:** 2026-12-28

MCIdentitySkills keeps an event log and an audit log.

## Added

- `/skill log events` shows what happened, and `/skill log audit` who changed what, with filters for the player, the type, the severity, the time and the server. Both need `mcoriax.mcidentity.skill.command.log`, which operators have. Whoever has it can also ask the AI, with `/skill ask`.
- Entries of MCIdentitySkills itself:
  - `skill.used`: A player used a skill, and whether it was cast, refused, cancelled by another plugin or failed. A click during the cooldown is not written.
  - `skill.equipped`: A skill went into a slot, or why it did not.
  - `skill.given`: A skill item was given to a player.
- Every use of a command, every menu, every use of an AI tool, each changed setting, failed and slow database calls, warnings, the start and the stop are recorded too.

The log never holds chat, passwords, tokens, keys, addresses, coordinates or items.

## Upgrading

Stop the server, update MCLibs to 0.14.0 or newer, replace the jar and start the server. Permissions you set stay as they are. With `database.type: central` in MCLibs, the central server needs 1.8.0 or newer.
