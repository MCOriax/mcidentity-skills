---
name: mcidentity-integration
description: How this add-on reads the active profession from the core MCIdentity plugin.
---

# Knowledge: MCIdentity Integration

MCIdentity is a **hard dependency**. It owns identities, professions, stats, and
sessions. This add-on reads exactly one thing from it: the profession of the
player's currently active identity.

## The contract

* MCIdentity exposes `IdentityProvider#getActiveProfession(UUID)`, a synchronous
  RAM-only lookup backed by its active session cache. It returns empty when the
  player has no active session — offline, or between identity swaps.
* That single call is the entire integration surface. Never read MCIdentity's
  database, its config, or its item formats, and never write to any of them.

## The binding

* `common` depends on the pure `ProfessionSource` interface, never on a
  MCIdentity type, so the restriction logic stays testable without the core
  plugin present.
* `bukkit` binds that interface to the live plugin at enable time and resolves
  the provider reflectively through the MCIdentity plugin's own classloader.
  This keeps the build free of a credentialed GitHub Packages dependency and
  keeps a core version bump from breaking this jar at compile time.
* Resolve once at enable, cache the handle, and treat any resolution failure as
  "no active profession" — which denies, never allows.

## Version coupling

* Adding a call to MCIdentity means adding a documented reflective lookup here
  and a note in `wiki/api.md`. Prefer widening what MCIdentity already exposes
  over reaching into its internals.
