# Changelog — 0.11.0

**Released:** 2026-12-23

The repository is now called **mcidentity-skills**, like the plugin. Nothing changes on a
server: the plugin name, the data folder, commands, permissions, settings and skill items
stay the same.

## Changed

- For developers: the libraries are `io.github.mcoriax:mcidentity-skills-api`,
  `mcidentity-skills-common` and `mcidentity-skills-bukkit`, in the package repository
  `MCOriax/mcidentity-skills`. Java packages and classes did not change.

## Upgrading

- On a server, replace the jar.
- In a build, change the artifact names and the repository address. Versions up to 0.10.0
  stay under the old artifact names.
- With `database.type: central`, equipping skills needs server-expressjs 0.8.1 or newer.
