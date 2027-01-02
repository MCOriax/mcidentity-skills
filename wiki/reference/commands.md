# Commands & Permissions

All commands live under `/skill`.

## The player's command

A player has one command and no arguments to remember:

```text
/skill
```

It opens your skill menu. Equipping happens inside that menu, so nothing else is needed: hold a skill item and click an
empty slot to equip it there. An equipped skill is permanent, so a slot that
already holds one refuses the click and says so. A skill you already have
equipped somewhere else is refused too: a skill is held in one slot or none.
Keep the item in your main hand until the answer arrives, and equip one skill at a
time.

Every other subcommand is administrative and reaches operators only.

## Commands

| Command | Description | Permission |
|---|---|---|
| `/skill` | Open your skill menu, and equip into it. | `mcoriax.mcidentity.skill.command.gui` |
| `/skill info` | Show what the item in your main hand stores, and whether you can use it. | `mcoriax.mcidentity.skill.command.info` |
| `/skill equip <slot>` | Equip the held skill item into one of your empty slots. | `mcoriax.mcidentity.skill.command.equip` |
| `/skill give <player> <skill> <profession> [cooldown]` | Create a skill item and give it to a player. | `mcoriax.mcidentity.skill.command.give` |
| `/skill clear` | Strip skill data from the item in your main hand, turning it back into an ordinary item. | `mcoriax.mcidentity.skill.command.clear` |
| `/skill version check` | Checks for a newer version, see [Version check](#version-check). | `mcoriax.mcidentity.skill.command.version` |

Every node in that table except the first is also granted by
`mcoriax.mcidentity.skill.admin`.

Each subcommand checks its own node and nothing else: granting
`mcoriax.mcidentity.skill.command.give` alone lets a helper run `/skill give`
without the rest of `.admin`. A sender who lacks the node is refused before the
subcommand does anything. Tab completion and the help text list only the
subcommands the sender holds the node for, and a click in the menu is refused
for a player whose `command.gui` node was revoked while the menu was open.

## Ask the AI

| Command | Permission | What it does |
| --- | --- | --- |
| `/skill ask <text>` | `mcoriax.mcidentity.skill.command.ask` | Asks the AI one question or gives it one task. |
| `/skill chat [text]` | `mcoriax.mcidentity.skill.command.chat` | Starts a conversation. Write in the chat, and type `exit` to end it. |

These need MCAgents and MCAgentsChat. The AI gets only the tools of this plugin that you may use yourself, so an answer
costs few tokens. It asks before it changes something, as your `/agents mode` says. Wait for an answer before you send
the next message. Everyone has both permissions.
Changing settings also needs `mcoriax.mcidentity.skill.command.settings`, which operators have.

## Chat alerts

MCIdentitySkills tells players in the chat what happened to them. Each alert is a setting that you can turn off, with
`/mclibs settings set MCIdentitySkills alerts.<name> false` or by asking the AI. It counts at once.

| Setting | The player is told |
| --- | --- |
| `alerts.skill_received` | They were given a skill item, by an operator or as a reward. |

## Event and audit log

MCIdentitySkills writes what happens to the log of MCLibs. `/skill log events` shows it, and `/skill log audit` shows who changed what.
Both need `mcoriax.mcidentity.skill.command.log`, which operators have. Whoever has it can also ask the AI, with `/skill ask`.

| Entry | Log | What it says |
| --- | --- | --- |
| `skill.used` | event | A player used a skill, and whether it was cast, refused, cancelled by another plugin or failed. A click during the cooldown is not written. |
| `skill.equipped` | event | A skill went into a slot, or why it did not. |
| `skill.given` | audit | A skill item was given to a player. |
| `skill.cleared` | audit | `/skill clear` stripped a skill item. |

Every use of a command, every menu a player opens, every use of an AI tool, each changed setting, failed and slow
database calls, warnings, the start and the stop are written too. The log never holds chat, passwords, tokens, keys,
addresses, coordinates or items. [The log of every plugin](https://github.com/MCEngine/mclibs/blob/master/wiki/guides/logs.md)
explains the filters and how long entries are kept.

## Permissions

| Node | Default | Grants |
|---|---|---|
| `mcoriax.mcidentity.skill.command.gui` | everyone | `/skill`, the menu |
| `mcoriax.mcidentity.skill.command.info` | `op` | `/skill info` |
| `mcoriax.mcidentity.skill.command.equip` | `op` | `/skill equip` |
| `mcoriax.mcidentity.skill.command.give` | `op` | `/skill give` |
| `mcoriax.mcidentity.skill.command.clear` | `op` | `/skill clear` |
| `mcoriax.mcidentity.skill.command.version` | `op` | `/skill version check` |
| `mcoriax.mcidentity.skill.admin` | `op` | Every administrative command at once (`info`, `equip`, `give`, `clear`, `version`) |
| `mcoriax.mcidentity.skill.*` | `op` | Every command in this plugin |

Of the nodes above, a player holds only `mcoriax.mcidentity.skill.command.gui`. Revoking
it takes the skill menu away from that player.

## The base `player` profession

No permission opens the skill menu for the base profession. While the reserved
`player` profession is worn:

* `/skill` refuses — the base profession has no skill menu.
* Equipping refuses, in the menu and through `/skill equip` alike — that
  base profession cannot hold a skill in a slot.

Wear another profession first. See
[professions.md](../information/profession-restriction.md).

## `/skill equip`

Administrative, and a duplicate of what a click in the menu does. It stays for
the cases a click cannot cover, such as filling a slot for a player who is
troubleshooting one. It obeys the same rules: an occupied slot is refused, and
there is no inverse.

## `/skill give`

```text
/skill give Steve quarry_sense miner 45
```

| Argument | Meaning |
|---|---|
| `<player>` | An online player to receive the item. |
| `<skill>` | The MythicMobs skill ID to cast. |
| `<profession>` | The MCIdentityProfessions profession system code allowed to use it. Stored lower-cased. |
| `[cooldown]` | Optional local re-use guard in seconds. Omit or pass `0` to leave cooldown entirely to MythicMobs. |

What does not fit into the player's inventory is dropped at their feet. Problems are
reported to whoever ran the command.

The command warns when MythicMobs does not currently know the skill ID, but
still creates the item — the skill may be defined in a pack that loads later.

## `/skill info`

Reading the item is the only way to see a skill's data. `/skill info` is that read, made visible:

```text
[Skill] Skill item stored on this player_head:
  Skill code: quarry_sense
  Profession: miner
  Cooldown: 45s
  Usable by you: no (profession_mismatch)
```

## What has no command

There is no command to list every skill item on the server, or to look up which
skill items a player carries: the way to find them is to look at the items.

## Version check

`/skill version check` compares the running version with the newest `v{version}` tag of
[MCOriax/mcidentity-skills](https://github.com/MCOriax/mcidentity-skills) and tells you the result. The plugin does the same
once after every server start, and writes the result to the server log. A `/reload` does not
repeat it. The command needs `mcoriax.mcidentity.skill.command.version`, which operators have by default.

The repository is public, so the check needs no token.
