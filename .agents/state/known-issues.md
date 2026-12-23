---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the mcidentity-skill repository.
tags:
  - agents/state
updated: 2026-12-22
---

# Known Issues

## No pull request build in CI ^no-pr-ci

- **Where:** `.github/workflows/`
- **Symptom:** Only `publish.yml` and `release.yml` exist, so nothing builds or tests a pull request.
- **Workaround:** Run the gates locally ([[ci-pipeline]]).
- **Evidence:** [[ci-pipeline]]

## Central server refuses real skill items ^central-skill-item-limit

- **Where:** `PUT /v1/identities/:uuid/skills/:slot` of the central server
- **Symptom:** The route accepts at most 255 characters and a serialized skill item is longer, so equipping with `database.type: central` fails. The player keeps the item. The route also replaces a filled slot, so `MCIdentitySkillCentralServer` reads the slot first and two servers writing at the same moment are not told apart.
- **Workaround:** Use a database that the servers share. The fix belongs in `MCEngine/server-expressjs`.
- **Evidence:** `common/src/main/java/io/github/mcoriax/mcidentityskill/common/central/MCIdentitySkillCentralServer.java`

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
