# Changelog — 0.9.1

**Released:** 2026-11-14

A patch release. Every platform `plugin.yml` lists MCMultiverse and MCRealm under
`softdepend`, so when either is installed it enables before MCIdentitySkill. Neither is required,
and MCIdentitySkill does not call either of them.

## Changed

- Every platform `plugin.yml` (engine, spigotmc, papermc, foliamc) lists `MCMultiverse`
  and `MCRealm` under `softdepend`, keeping `MythicMobs` and `MCAgents` (#53).

## Upgrading

Drop in the new jar. No config, storage, command or permission change. MCIdentity 5.0.0 or later is still
required.
