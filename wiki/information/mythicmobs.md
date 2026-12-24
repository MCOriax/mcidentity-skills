# MythicMobs Integration

MythicMobs is an **optional dependency** (`softdepend`). It owns every skill
behaviour; this plugin owns only who may cast what. Without it the plugin still
loads and writes its data folder, but no skill can be cast.

## The boundary

```text
   MCIdentitySkills                      MythicMobs
   ────────────────                      ──────────
   reads skill_code from the item  ──▶   resolves the skill
   checks the holder's profession        runs damage, targeting,
   fires a cancellable event             particles, effect timing
                                   ◀──   reports success or failure
```

The `skill_code` stored in a skill item's PDC **is** a MythicMobs skill ID.
Casting an item means asking MythicMobs to run that skill with the player as
caster. Nothing about how a skill behaves is implemented in this plugin — if a
change is about damage numbers, range, or visuals, it belongs in your MythicMobs
skill configuration, not here.

## Order of operations

1. The item is read from the player's hand.
2. The profession restriction is checked. **A denial stops here** — MythicMobs is
   never consulted for a player in the wrong profession.
3. Any local `cooldown_seconds` guard is checked.
4. A cancellable `MCIdentitySkillUseEvent` is fired for other plugins.
5. Only then is the skill handed to MythicMobs.

## Failure behaviour

Startup and runtime fail differently, on purpose:

* **MythicMobs missing** — the plugin logs a warning at startup and stays
  enabled. Every cast is refused, never allowed: the player is told the skill
  could not be cast, and the reason is logged once. Install MythicMobs and
  restart to cast skills.
* **Unknown skill ID at cast time** — logged as a warning, and the player is told
  the skill could not be cast. The exception never reaches the game thread.

`/skill give` warns immediately when MythicMobs cannot resolve the ID you typed,
so a typo surfaces at creation time rather than the first time somebody
right-clicks. The item is still created: the skill may live in a MythicMobs pack
that loads later.

## For developers

All MythicMobs access goes through one bridge class in the `bukkit` module. No
listener or command imports a MythicMobs type, so an upstream API change touches
exactly one file.

## Custom skills from other plugins

Another plugin can register its own skill. An item with that skill code runs it instead of a
MythicMobs skill, after the same profession and cooldown checks, also without MythicMobs.
