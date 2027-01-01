# System Architecture

## Module layout

The build is a Gradle multi-project. Pure Java modules never import a platform
type; platform code lives in `bukkit`. All
packages sit under `io.github.mcoriax.mcidentityskills`. Other plugins reach the plugin through `MCIdentitySkillsProvider`.

| Module | Role |
|---|---|
| `api` | Pure Java contracts: the skill model and the access decision types. |
| `common` | Pure Java logic: profession matching and the access policy. |
| `tools` | Pure Java MCAgents AI tools; see [AI Tools](../reference/ai-tools.md). |
| `bukkit` | The plugin on every server: the plugin class, the PDC codec, listeners, commands, and the MythicMobs bridge. Holds `plugin.yml` and the setting defaults (`DefaultSettings`), and builds the server jar. |

## Storage architecture

A skill item carries its own data in the Minecraft `ItemStack` Persistent Data
Container. The database holds one table, which item a player has equipped in which
slot; see [Equipped Skill Storage](../reference/equipped-skill-storage.md).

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
  with it.
* A skill item is not "registered" anywhere. An item is a skill item exactly
  when its PDC says so.

## Integration boundaries

```text
  MCIdentityProfessions ──(active profession)──▶ MCIdentitySkills ──(skill id)──▶ MythicMobs
   professions, stats,                who may use what                 behaviour:
   worn profession                                                     damage, effects
```

MCIdentityProfessions, with the MCIdentity core below it, is a **hard dependency**, verified at enable time; without it the
plugin disables itself rather than degrading into unrestricted skills.
MythicMobs is a **soft dependency**: without it the plugin enables and refuses
every cast, so a skill is never let through, only never cast.

* From MCIdentityProfessions this plugin reads exactly one thing: the profession the
  player currently wears, a synchronous RAM lookup from its session
  cache.
* To MythicMobs this plugin sends exactly one thing: a request to cast a named
  skill with the player as caster.

## Threading

`bukkit` targets the plain spigot-api and schedules through the MCLibs
`PlatformScheduler`, which detects Folia at enable time. Item and inventory
writes always land on the thread that owns the player.
