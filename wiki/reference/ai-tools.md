# AI Tools (MCAgents)

When the [MCAgents](https://github.com/MCPaimon/mcagents) plugin is installed,
MCIdentitySkill registers two read-only tools with it, so a player can ask the AI
about their own skills in plain language.

MCAgents is **optional**. It is declared as a `softdepend`: without it the add-on
behaves exactly as before and logs one info line at enable. If MCAgents is present
but the tools cannot be bound to it, one warning is logged and the add-on carries on.

## Who can use them

Every player, with no permission node. The tools only ever report the caller's own
data and take no arguments, so there is no way to point them at another player.

A call that does not come from an online player — the console, the server, a guild
account, an offline or unknown UUID — is refused with an error. Nothing either tool
does changes any data.

## Tools

| Tool | Returns |
|---|---|
| `get_my_equipped_skills` | The worn profession, how many of its ten skill slots are filled, and for each filled slot the skill's name, MythicMobs skill code, required profession, and its cooldown with the time left. |
| `get_my_skill_cooldowns` | For each equipped skill, whether it is ready or how many seconds remain. A skill whose item sets no cooldown is reported as timed by MythicMobs. |

Both read the player's own equipped skills and worn profession right now. A player wearing no profession,
or the base profession, is told so instead of being shown an empty list. If the
equipped skills cannot be read — storage unreachable, the plugin reloading — the
tool says so as an error rather than claiming there are none.

Cooldowns are this add-on's own re-use guard, which lives in memory and resets on
restart; MythicMobs keeps its own cooldowns (see [MythicMobs](../information/mythicmobs.md)).

## How the binding works

The tools live in the pure Java `tools` module and do not compile against MCAgents.
At enable time the `bukkit` module looks up the MCAgents plugin, loads its
`AITool` interface from that plugin's class loader, wraps each tool in a proxy of
that interface, and calls `registerTool` on the MCAgents provider. The slot read is
asynchronous and stored items are decoded on the thread that owns the player, so the
tools are safe on Folia.

## Permissions

Every tool has a permission node. MCAgents 6.9.0 and later only offer a player the
tools they are OP for or hold the node of, so nobody spends tokens on a tool they cannot
use, and they check the node again when the tool runs. The server caller is never
restricted. Older MCAgents versions ignore the nodes.

| Tool | Node | Default |
|---|---|---|
| `get_my_equipped_skills` | `mcoriax.mcidentity.skill.tool.get_my_equipped_skills` | `true` |
| `get_my_skill_cooldowns` | `mcoriax.mcidentity.skill.tool.get_my_skill_cooldowns` | `true` |

`mcoriax.mcidentity.skill.tool.*` grants every tool with a `true` default; deny one node to hide that tool from a player.
