---
name: safe-degradation
description: Fail-closed policy for restriction checks and fail-soft policy for skill execution.
---

# Ethics: Safe Degradation

Two different failure modes, two different rules.

## Restriction checks fail closed

Anything that prevents the plugin from **proving** a player is allowed to use a
skill item denies the action:

* The active profession cannot be read from MCIdentity.
* The item's PDC is missing a required key or holds an unparseable value.
* The integration handle could not be resolved at enable time.

Never invent a permissive default. "Unknown" means "no".

## Skill execution fails soft

Once a player is allowed, a failure to actually cast must not break the game
thread:

* An unknown MythicMobs skill ID logs a warning and tells the player the skill
  could not be cast.
* An exception thrown by MythicMobs is caught at the bridge, never propagated
  into a listener.
* A cast failure is never retried in a loop.

## Startup

Missing hard dependencies disable the plugin with a severe log message. Running
without MCIdentity or MythicMobs would mean either unrestricted skills or skills
that do nothing, and both are worse than not loading.
