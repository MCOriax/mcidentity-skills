# Changelog — 0.7.0

**Released:** 2026-10-30

*Every `/skill` subcommand now requires its own permission node, and the oversized classes
are split so each file has one job.*

## Fixed

- **`/skill` permission checks** (#36) — a sender without a subcommand's node was told
  they lacked permission and the subcommand then ran anyway. `/skill`, `/skill info` and
  `/skill equip` were reachable without their nodes. The handler now stops on a refusal.
- **Per-node grants** (#36) — `/skill give` and `/skill clear` also demanded
  `mcoriax.mcidentity.skill.admin`, so granting `command.give` or `command.clear` on its
  own did nothing. Each subcommand now checks only its own node, which `.admin` and `.*`
  still grant as children.

## Changed

- **Tab completion and help** (#36) — each subcommand is offered only to a sender holding
  its node, instead of all of them to `.admin` holders and none to anyone else.
- **Skill menu** (#36) — a click re-checks `command.gui`, so a node revoked while the menu
  is open stops the equip too.
- **Internal structure** (#37) — `/skill` routes to one handler per subcommand; the storage
  backends share one worker pool (`DatabaseTasks`) and row type; the bootstrap's dependency
  checks and `database` settings, the equip service's skill-code comparison and the
  skill service's event firing moved into their own classes. No config key, schema,
  message, or `api` type changed.
