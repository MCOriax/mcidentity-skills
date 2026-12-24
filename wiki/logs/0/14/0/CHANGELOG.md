# Changelog: 0.14.0

**Released:** 2026-12-24

MCIdentitySkills can tell you when a newer version exists.

## Added

- `/skill version check` tells you whether a newer version of MCIdentitySkills exists. It needs
  `mcoriax.mcidentity.skill.command.version`, which operators have by default.
- MCIdentitySkills makes the same check once after every server start and writes the result to
  the server log.
- `version_check.token` in `config.yml`: a GitHub token that may read the private repository.
  Blank uses the environment variable `GITHUB_TOKEN`.

## Changed

- Needs MCLibs 0.5.0 or newer.
- For developers: `getAgentsSettings`, `getAgentsModel` and `getAgentsToken` moved from
  `MCIdentitySkillsPlugin` to `MCIdentitySkillsProvider`, which the services manager gives.

## Upgrading

Update MCLibs to 0.5.0 or newer together with MCIdentitySkills, then restart. Data and existing
commands and permissions did not change. An existing `config.yml` keeps working; add
`version_check.token` to it for the version check.
