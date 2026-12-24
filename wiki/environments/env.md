# Environment & Configuration

The plugin reads its settings from `config.yml` only. Environment variables are used by
the build.

## Build and release environment variables

```text
# Credentials for the GitHub Maven registry. Every build reads the MCIdentity
# artifacts from it; publishing the api, common, and bukkit jars writes to it.
GITHUB_ACTOR=your_github_username
GITHUB_TOKEN=your_github_token
```

Credentials are read from the environment only. Never hardcode them, and never
commit them.

## config.yml

Written to `plugins/MCIdentitySkills/config.yml` on first start.

```yaml
# Master switch. The plugin generates no data files and registers nothing
# until this is turned on.
enable: false
```

`database.type` selects where equipped skills are stored: `sqlite` (default), `mysql`,
`postgresql`, `mongodb` or `central`. Each type except `central` reads the block of its own
name under `database`; `central` reads `central_server`. An unknown type, or a
`central_server.url` that does not start with `http://` or `https://`, disables the plugin
with a message. See [Equipped Skill Storage](../reference/equipped-skill-storage.md).

## AI agent model and key

The `agents` block chooses the AI model and the OpenRouter API key MCIdentitySkills's agent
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

Every key ships as `global`, which reads the same key from
`plugins/MCAgents/config.yml` at runtime, so the whole server shares one key and one
model per modality. Any other value is used as written: an OpenRouter model id such as
`openrouter/free` for a modality, or an OpenRouter API key for `token`. A blank value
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
