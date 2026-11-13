# System Architecture

## Module layout

The build is a Gradle multi-project. Pure Java modules never import a platform
type; platform code lives in `bukkit` and the `platforms:*` entry points. All
packages sit under `io.github.mcoriax.mcidentityskill`.

| Module | Role |
|---|---|
| `api` | Pure Java contracts: the skill model and the access decision types. |
| `common` | Pure Java logic: profession matching and the access policy. |
| `tools` | Pure Java MCAgents AI tools and the reflective adapter that registers them; see [AI Tools](../reference/ai-tools.md). |
| `bukkit` | Shared Bukkit core: the PDC codec, listeners, commands, the MythicMobs bridge, and the scheduler registry. |
| `platforms:spigotmc` | SpigotMC entry point. |
| `platforms:papermc` | PaperMC entry point. |
| `platforms:foliamc` | Folia entry point and its region-aware scheduler. |
| `platforms:engine` | Universal entry point; detects the server at enable time and bundles the other three. The only distributed jar. |

## Storage architecture

**There is none.** This is the defining property of the plugin.

Every skill item carries its own data in the Minecraft `ItemStack` Persistent
Data Container. There is no abilities table, no skills table, no schema, no
migration, and no cache of skill records keyed by player.

```text
   ┌──────────────────────────────┐
   │  ItemStack                   │
   │  └─ ItemMeta                 │
   │     └─ PersistentDataContainer
   │        ├─ mcidentityskill:skill_code  → MythicMobs skill ID
   │        ├─ mcidentityskill:profession  → allowed profession
   │        └─ … optional presentation keys
   └──────────────────────────────┘
```

Consequences worth designing around:

* The item is the record. Trading, dropping, or storing the item moves its data
  with it, and no row can be orphaned by a destroyed or duplicated item.
* Nothing needs loading at enable time, so the plugin has no cold-boot window.
* A skill item is not "registered" anywhere. An item is a skill item exactly
  when its PDC says so.

## Integration boundaries

```text
  MCIdentity ──(active profession)──▶ MCIdentitySkill ──(skill id)──▶ MythicMobs
   identity, stats,                   who may use what                behaviour:
   sessions                                                           damage, effects
```

MCIdentity is a **hard dependency**, verified at enable time; without it the
plugin disables itself rather than degrading into unrestricted skills.
MythicMobs is a **soft dependency**: without it the plugin enables and refuses
every cast, so a skill is never let through, only never cast.

* From MCIdentity this plugin reads exactly one thing: the profession of the
  player's currently active identity, a synchronous RAM lookup from its session
  cache.
* To MythicMobs this plugin sends exactly one thing: a request to cast a named
  skill with the player as caster.

## Threading

`bukkit` targets the plain spigot-api and schedules through the
`PlatformScheduler` abstraction, which the core plugin supplies. Spigot and Paper
share the core's classic Bukkit scheduler; Folia uses a region-aware
implementation from this plugin. The universal engine jar
detects the running server and installs the matching one, so item and inventory
writes always land on the thread that owns the player.
