# Changelog: 0.16.0

**Released:** 2026-12-25

Fixes from a security check of the plugin. A skill item now works only when this server made it.

## Added

- Every skill item has a seal that only your server can make. The key is `skill_items.key` in `config.yml`, or the environment variable `MCIDENTITY_SKILLS_ITEM_KEY`. Without them the plugin makes a key in the file `item.key`.

## Fixed

- A player in creative mode could make a skill item with any skill. An item without a valid seal does nothing now.
- The same skill could be in two slots, and an item could be stored twice, when two servers acted at once.
- An item was given back although it was stored.
- An item given to a dead player was lost. It now drops at their feet.
- A right click in the air did not cast a skill.
- Leaving and joining again ended every cooldown.

## Changed

- MySQL and PostgreSQL connections are encrypted when the database can do it. The new key `ssl: true` also checks the certificate.
- The central server must have an `https` address, unless it runs on the same machine. An issued key (`mcc_...`) signs each request and is never sent.

## Upgrading

Needs MCLibs 0.8.0 and MCIdentity 7.0.0 or newer. Update them first. Skill items made before stop working. Drop the skill tables of a test server once, because they have new rules. On a network, give every server the same `skill_items.key` and keep a copy: without it every skill item is useless.
