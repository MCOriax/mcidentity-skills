# Changelog: 0.18.3

**Released:** 2026-12-28

Players are told only about the commands they may use.

## Fixed

- The server no longer prints the operator commands of MCIdentitySkills to every player: the usage line of `/skill` only points to `/skill help`, which lists what the reader may use.
- The server hides `/skill` from a player who has none of its permissions.
- The help names the skill menu only to someone who may open it.

## Upgrading

Stop the server, replace the jar and start it. Permissions you set stay as they are. Update MCLibs to 0.13.1 too, which answers `help` for commands that have no help of their own.
