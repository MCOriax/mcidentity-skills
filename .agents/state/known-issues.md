---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the mcidentity-skills repository.
tags:
  - agents/state
updated: 2026-12-23
---

# Known Issues

## No pull request build in CI ^no-pr-ci

- **Where:** `.github/workflows/`
- **Symptom:** Only `publish.yml` and `release.yml` exist, so nothing builds or tests a pull request.
- **Workaround:** Run the gates locally ([[ci-pipeline]]).
- **Evidence:** [[ci-pipeline]]

## Central server cannot tell two writers of one slot apart ^central-slot-race

- **Where:** `PUT /v1/identities/:uuid/skills/:slot` of the central server
- **Symptom:** The route replaces a filled slot, so `MCIdentitySkillCentralServer` reads the slot first, and of two servers writing at the same moment the last one wins. Whole skill items need `MCEngine/server-expressjs` 0.8.1 or newer; older ones refuse anything over 255 characters.
- **Workaround:** None needed in practice: a proxy keeps a player on one server.
- **Evidence:** `common/src/main/java/io/github/mcoriax/mcidentityskills/common/central/MCIdentitySkillCentralServer.java`

## Same skill in two slots from two servers ^two-server-duplicate

- **Where:** `SkillEquipService`
- **Symptom:** The held-once rule compares the items of all slots before the insert. One player equipping the same skill into two different slots on two servers at the same moment passes both checks. No table column holds the skill code, so the database cannot refuse it.
- **Workaround:** None needed in practice: a proxy keeps a player on one server.
- **Evidence:** [[equipped-skills]]

## Item only in the log when the player leaves during a failed write ^failed-write-player-gone

- **Where:** `SkillEquipService#giveBack`
- **Symptom:** When a write fails and the player has left or died, the item cannot be handed back. A severe log line holds the serialized item.
- **Workaround:** Restore it from the log line, or create the item again with `/skill give`.
- **Evidence:** [[equipped-skills]]
