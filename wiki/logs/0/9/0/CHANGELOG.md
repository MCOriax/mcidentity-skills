# Changelog — 0.9.0

**Released:** 2026-11-14

A minor release for MCIdentity 5.0.0 profession wearing. A player has one character, keyed
by their own UUID, and wears one profession at a time; skill access checks the worn
profession and equipped skills belong to the player.

## Changed

- `DefaultSkillAccessPolicy` and `SkillEquipService` read only the worn profession through
  `ProfessionSource` (#49).
- `ActiveProfession(playerUuid, professionCode)` replaces `ActiveIdentity`;
  `NO_ACTIVE_IDENTITY` and `NO_IDENTITY` are now `NO_ACTIVE_PROFESSION` and `NO_PROFESSION` (#49).
- `identity_equipped_skills` is keyed by `player_uuid` on every backend; the central routes
  keep their paths and carry the player UUID (#49).
- MCIdentity 5.0.0 or newer is required (#49).

## Removed

- `IdentitySource` and the MCIdentity session cache bridge (#49).

## Upgrading

No migration: start from a fresh skill database, and install MCIdentity 5.0.0 first.
