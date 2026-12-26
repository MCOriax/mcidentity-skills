# Changelog: 0.18.1

**Released:** 2026-12-26

The version check uses the token that MCLibs keeps for all plugins. It needs MCLibs 0.13.0 or newer.

## Changed

- The version check takes its GitHub token from `/mclibs token set github global`, set once for every plugin.

## Removed

- The setting `version_check.token`.
