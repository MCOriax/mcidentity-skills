# AI Tools (MCAgents)

When the [MCAgents](https://github.com/MCPaimon/mcagents) plugin is installed,
MCIdentitySkills registers AI tools with it, so a player can ask the AI
about their own skills in plain language.

MCAgents is **optional**. It is declared as a `softdepend`: without it the add-on
behaves exactly as before and logs one info line at enable. If MCAgents is present
but the tools cannot be bound to it, one warning is logged and the add-on carries on.

## Who can use them

Every player may use the two read tools. They only ever report the caller's own
data and take no arguments, so there is no way to point them at another player.

A read call that does not come from an online player — the console, the server, a guild
account, an offline or unknown UUID — is refused with an error. Neither read tool
changes any data. The tools that change something are under [Operator tools](#operator-tools).

## Tools

| Tool | Returns |
|---|---|
| `get_my_equipped_skills` | The worn profession, how many of its ten skill slots are filled, and for each filled slot the skill's name, MythicMobs skill code, required profession, and its cooldown with the time left. |
| `get_my_skill_cooldowns` | For each equipped skill, whether it is ready or how many seconds remain. A skill whose item sets no cooldown is reported as timed by MythicMobs. |

Both read the player's own equipped skills and worn profession right now. A player wearing no profession,
or the base profession, is told so instead of being shown an empty list. If the
equipped skills cannot be read — storage unreachable, the plugin reloading — the
tool says so as an error rather than claiming there are none.

Cooldowns are this add-on's own re-use guard, which lives in memory. It outlives a
reconnect and resets on a server restart; MythicMobs keeps its own cooldowns (see [MythicMobs](../information/mythicmobs.md)).

## How the binding works

The tools live in the pure Java `tools` module and implement the agent contract of MCLibs.
MCAgents provides the service behind that contract, and the add-on registers its tools
with it at enable time. The slot read is asynchronous and stored items are decoded on the
thread that owns the player, so the tools are safe on Folia.

## Permissions

Every tool has a permission node. MCAgents offers a player the
tools they are OP for or hold the node of, so nobody spends tokens on a tool they cannot
use, and it checks the node again when the tool runs. The server caller is never
restricted.

| Tool | Node | Default |
|---|---|---|
| `get_my_equipped_skills` | `mcoriax.mcidentity.skill.tool.get_my_equipped_skills` | `true` |
| `get_my_skill_cooldowns` | `mcoriax.mcidentity.skill.tool.get_my_skill_cooldowns` | `true` |

`mcoriax.mcidentity.skill.tool.*` grants every tool with a `true` default; deny one node to hide that tool from a player.

## Operator tools

| Tool | Arguments | Does |
|---|---|---|
| `get_player_equipped_skills` | `player`, a name or a UUID, also offline | Lists the skills the player has equipped. It only reads. |
| `give_skill_item` | `player`, `skill`, `profession`, optional `cooldown` | Gives an online player a skill item, as `/skill give` does. |
| `equip_held_skill` | `slot` | Equips the skill item the calling player holds, as `/skill equip` does. It is permanent. |

The node of each is `mcoriax.mcidentity.skill.tool.<name>`, default `op`, and each call that changes something waits for a confirmation.
`give_skill_item` is in the `reward` category, so another plugin can give a skill item as a reward.
