---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the mcidentity-skills repository.
tags:
  - agents/state
updated: 2026-12-25
---

# Known Issues

## No pull request build in CI ^no-pr-ci

- **Where:** `.github/workflows/`
- **Symptom:** Only `publish.yml` and `release.yml` exist, so nothing builds or tests a pull request.
- **Workaround:** Run the gates locally ([[ci-pipeline]]).
- **Evidence:** [[ci-pipeline]]

## Item only in the log when the player leaves during a failed write ^failed-write-player-gone

- **Where:** `SkillEquipService#store`
- **Symptom:** When a write fails and the player has left, or the slot cannot be read after the failure, the item is not handed back. A severe log line holds the serialized item.
- **Workaround:** Restore it from the log line, or create the item again with `/skill give`.
- **Evidence:** [[equipped-skills]]

## Cooldowns end with a server restart ^cooldown-restart

- **Where:** `SkillCooldowns`
- **Symptom:** Item cooldowns live in memory. They outlive a reconnect, but not a restart or a change of the server.
- **Workaround:** Use the cooldown of MythicMobs for a skill that must stay blocked for longer. No player can cause a restart, so this is accepted.
- **Evidence:** `common/src/main/java/io/github/mcoriax/mcidentityskills/common/SkillCooldowns.java`
