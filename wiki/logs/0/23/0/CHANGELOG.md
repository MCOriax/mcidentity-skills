# Changelog: 0.23.0

**Released:** 2027-01-02

## Added

- A player reads in the chat when they are given a skill item, by an operator or as a reward. Turn it off with `alerts.skill_received`.
- Operators can ask the AI for the equipped skills of any player, by name or UUID, also of someone who is offline. The tool is `get_player_equipped_skills`.

## Changed

- MCLibs 0.20.0 or newer is required. Update it first.

## Upgrading

Stop the server, replace the jar and start it.
