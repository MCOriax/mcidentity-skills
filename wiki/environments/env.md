# Environment & Configuration

MCLibs keeps the settings of this plugin. One of them, the key of the skill items,
may come from an environment variable. The other variables here are used by the build.

## Build and release environment variables

```text
# Credentials for the GitHub Maven registry. Every build reads the MCIdentityProfessions, MCIdentity
# artifacts from it; publishing the api, common, and bukkit jars writes to it.
GITHUB_ACTOR=your_github_username
GITHUB_TOKEN=your_github_token
```

Credentials are read from the environment only. Never hardcode them, and never
commit them.

## Settings

MCIdentitySkills has no `config.yml`. MCLibs keeps the settings of every plugin in one database, and all servers that
share this database have the same settings. Without any setup, MCIdentitySkills runs on the defaults below.

There are two ways to change a setting:

* **Ask the AI:** `/skill chat` or `/skill ask <text>`, such as "keep the equipped skills in MySQL". This needs MCAgents and
  MCAgentsChat, and the node `mcoriax.mcidentity.skill.command.settings`, which operators have. The AI never gets a password, token or key:
  you type it in the chat when you are asked, and it goes straight into the database, encrypted.
* **By command:** `/mclibs settings set MCIdentitySkills <setting> <value>`, in the game or in the console, for operators. `/mclibs settings get
  MCIdentitySkills` shows every setting. A password, token or key is set with `/mclibs settings secret MCIdentitySkills <setting>`: you type it
  after the command, when you are asked.

A change counts after a restart. [Settings of every plugin](https://github.com/MCEngine/mclibs/blob/master/wiki/guides/settings.md)
explains how servers share settings, the key file, and settings of one server only.

When MCLibs uses a shared database that MCIdentitySkills supports, MCIdentitySkills keeps its data there too. Set `database.type` only when MCIdentitySkills should use
another one.

`database.type` selects where equipped skills are stored: `sqlite` (default), `mysql`,
`postgresql`, `mongodb` or `central`. Each type except `central` reads the block of its own
name under `database`; `central` reads `central_server`. An unknown type, or a
`central_server.url` that is not `https` (or `http` to this machine), disables the plugin
with a message. See [Equipped Skill Storage](../reference/equipped-skill-storage.md).

`database.mysql.ssl` and `database.postgresql.ssl` are `false` by default: the connection is
encrypted when the server can. `true` also refuses a server without a valid certificate.

## Key of the skill items

Every skill item carries a [seal](../reference/pdc.md#the-seal) made with a secret key, so nobody
can make a skill item in creative mode. The plugin takes the first key it finds:

1. `skill_items.key` in the settings
2. the environment variable `MCIDENTITY_SKILLS_ITEM_KEY`

Without one, the plugin makes a random key on the first start and saves it in the settings, encrypted.

One server needs no setup. On a network where players take items or slots from server to server,
**every server needs the same key**. Servers that share the database of MCLibs have it already.
On the others, type the same key after `/mclibs settings secret MCIdentitySkills skill_items.key`, or use the
variable. A key has at least 32 characters; a shorter one disables the plugin.

Keep the key secret, and back up the database of MCLibs and its `settings.key` with the world. After a change of the key every older skill
item is refused, and older equipped skills are shown but not readable for tools and other plugins.

## AI agent model and key

The `agents` block chooses the AI model and the API key MCIdentitySkills's agent
work runs on:

```yaml
agents:
  token: global
  text: global
  image: global
  video: global
  speech: global
  decisions: global
  embeddings: global
  rerank: global
  transcription: global
  audio: global
```

Every key ships as `global`, which reads the same key from the settings of MCAgents at runtime, so the whole server shares one key and one
model per modality. Any other value is used as written: a model such as `openrouter/free`, or `{provider}:{model}` for another provider of MCAgents, for a modality, or an API key for `token`. A blank value
counts as `global`. Without MCAgents a `global` value is empty.

Other plugins read the resolved pair from `MCIdentitySkillsProvider#getAgentsModel()` and
`#getAgentsToken()`; `#getAgentsSettings()` returns the block as configured. On enable
the plugin logs `AI agent model: global (MCAgents)` or the explicit model. The key is
never logged.

## What is not configurable

* **The profession restriction itself.** It cannot be turned off. A build where
  skill items work regardless of profession is not a supported configuration.
* **Skill behaviour.** Cast behaviour is authored in MythicMobs' own
  configuration, not here.
