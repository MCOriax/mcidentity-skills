# Changelog — 0.8.1

**Released:** 2026-11-13

A patch release. MCIdentitySkill now loads on a server without MythicMobs, so it writes its
`plugins/MCIdentitySkill/` folder and `config.yml` like the other MCIdentity add-ons.

## Fixed

- The plugin was skipped by the server, shown in red in `/plugins`, and never created its
  data folder when MythicMobs was not installed (#46).

## Changed

- MythicMobs is a soft dependency (`softdepend`). Without it the plugin enables, logs a
  warning once, and refuses every skill cast. A skill is never let through (#46).

## Upgrading

Drop in the new jar. With MythicMobs installed nothing changes. Without it, the plugin now
writes its config on first start; install MythicMobs to cast skills.
