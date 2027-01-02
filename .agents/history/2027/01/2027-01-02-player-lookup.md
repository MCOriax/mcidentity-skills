---
name: Skills Alert and Player Lookup
description: Release 0.23.0, a chat message for the player when somebody changes their skills, and the skills of any player for operators.
tags:
  - agents/history
date: 2027-01-02
---

# Skills Alert and Player Lookup

- A change by an operator, a reward or the AI is told to the player through `PlayerAlerts` of MCLibs 0.20.0, with the setting `alerts.skill_received`.
- `get_player_equipped_skills` comes from `PlayerLookupTool` and reads offline players.
