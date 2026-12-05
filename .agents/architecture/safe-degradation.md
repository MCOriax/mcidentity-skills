---
name: Safe Degradation
description: How MCIdentitySkill fails, with restriction checks failing closed and skill casts and storage failing soft.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[hard-dependencies]]"
  - "[[storage-backends]]"
source-paths:
  - bukkit/
updated: 2026-12-05
---

# Safe Degradation

## Restriction checks fail closed

Anything that stops the plugin from proving a player may use a skill item denies the
action:

* The active profession cannot be read from MCIdentity.
* The item's PDC is missing a required key or holds an unparseable value.
* The integration handle could not be resolved at enable time.

Never invent a permissive default. "Unknown" means "no".

## Casts fail soft

Once a player is allowed, a failure to cast must not break the game thread:

* MythicMobs absent: every cast is refused and the reason logged once.
* An unknown MythicMobs skill ID logs a warning and tells the player the skill could not be
  cast.
* An exception from MythicMobs is caught in `MythicSkillCaster`, never propagated into a
  listener, and never retried in a loop.

## Storage fails soft, schema fails loud

A failed read of equipped slots shows "nothing equipped"; a failed write logs. Schema
initialization fails loudly so startup reports it
([[storage-backends]]).

## Startup

A missing or too old MCIdentity disables the plugin with a severe log message
([[hard-dependencies]]).
