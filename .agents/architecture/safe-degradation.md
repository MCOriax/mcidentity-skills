---
name: Safe Degradation
description: How MCIdentitySkills fails, with restriction checks failing closed and skill casts failing soft and storage failures reaching the player.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[hard-dependencies]]"
  - "[[storage-backends]]"
source-paths:
  - bukkit/
updated: 2026-12-25
---

# Safe Degradation

## Restriction checks fail closed

Anything that stops the plugin from proving a player may use a skill item denies the
action:

* The active profession cannot be read from MCIdentityProfessions.
* The item's PDC is missing a required key or the seal, or holds an unparseable value.

Never invent a permissive default. "Unknown" means "no".

## Casts fail soft

Once a player is allowed, a failure to cast must not break the game thread:

* MythicMobs absent: every cast is refused and the reason logged once.
* An unknown MythicMobs skill ID logs a warning and tells the player the skill could not be
  cast.
* An exception from MythicMobs is caught in `MythicSkillCaster`, never propagated into a
  listener, and never retried in a loop.

## Storage never invents an answer

A failed read or write reaches the caller. The menu does not open, an equip is refused and
the player keeps the item (or the log does, see [[equipped-skills]]), and the AI tools report an error. Never report a failed read as
"nothing equipped": that shows a taken slot as free. A failed schema initialization is
logged and tried again until it succeeds ([[storage-backends]]).

## Startup

An unknown `database.type`, a central URL that is not https (or http to this machine), or an item key
that cannot be loaded disables the plugin
with a severe log message.
A missing or too old MCIdentity disables the plugin with a severe log message
([[hard-dependencies]]).
