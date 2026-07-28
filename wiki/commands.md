# Commands & Permissions

All commands live under `/skill`.

## Commands

| Command | Description | Permission |
|---|---|---|
| `/skill` | Show the usage summary. | none |
| `/skill info` | Show what the item in your main hand stores, and whether you can use it. | none |
| `/skill give <player> <skill> <profession> [cooldown]` | Create a skill item and give it to a player. | `mcidentityskill.admin` |
| `/skill clear` | Strip skill data from the item in your main hand, turning it back into an ordinary item. | `mcidentityskill.admin` |

## Permissions

| Node | Default | Grants |
|---|---|---|
| `mcidentityskill.admin` | `op` | Creating and editing skill items (`give`, `clear`) |

## `/skill give`

```text
/skill give Steve quarry_sense miner 45
```

| Argument | Meaning |
|---|---|
| `<player>` | An online player to receive the item. |
| `<skill>` | The MythicMobs skill ID to cast. |
| `<profession>` | The MCIdentity profession system code allowed to use it. Stored lower-cased. |
| `[cooldown]` | Optional local re-use guard in seconds. Omit or pass `0` to leave cooldown entirely to MythicMobs. |

The command warns when MythicMobs does not currently know the skill ID, but
still creates the item — the skill may be defined in a pack that loads later.

## `/skill info`

Because there is no database, reading the item is the only way to see a skill's
data. `/skill info` is that read, made visible:

```text
[Skill] Skill item stored on this player_head:
  Skill code: quarry_sense
  Profession: miner
  Cooldown: 45s
  Usable by you: no (profession_mismatch)
```

## What has no command

There is no command to list every skill item on the server, or to look up which
skills a player owns. Those questions have no answer in this architecture: a
player owns exactly the skill items in their inventory, and the way to find them
is to look at the items.
