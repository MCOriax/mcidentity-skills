# Environment & Configuration

The plugin connects to nothing at runtime: no database, no REST API, no
telemetry. It therefore has no runtime environment variables and no secrets.

## Build and release environment variables

```text
# Path to a test server's plugins folder. When set, `./gradlew build` copies the
# universal jar there and removes older jars of this project first. Optional.
ENGINE_PLUGIN_JAR_PATH=/path/to/server/plugins

# Credentials for publishing the api, common, and bukkit jars to the GitHub
# Maven registry. Required only when running the publish task.
GITHUB_ACTOR=your_github_username
GITHUB_TOKEN=your_github_token
```

Credentials are read from the environment only. Never hardcode them, and never
commit them.

## config.yml

Written to `plugins/MCIdentitySkill/config.yml` on first start.

```yaml
# Master switch. The plugin generates no data files and registers nothing
# until this is turned on.
enable: false
```

There is deliberately no storage section. Skill data lives on the item, so there
is nothing to configure a backend for.

## AI agent model and key

The `agents` block chooses the AI model and the OpenRouter API key MCIdentitySkill's agent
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

The nine modality keys (`text`, `image`, `video`, `speech`, `decisions`, `embeddings`,
`rerank`, `transcription`, `audio`) ship as `global`. Each is read on its own:
`global` resolves the same key from MCAgents (6.3.0 or later; an older MCAgents
resolves only the text model), and any other value is an OpenRouter model id. An
`agents.model` left over from an older `config.yml` is read as the text model.

- **`global`** (the shipped value of both) means "whatever MCAgents is configured
  with". The value is read at runtime from `agents.model` / `agents.token` in
  `plugins/MCAgents/config.yml`, through the public `getAgentsModel()` and
  `getAgentsToken()` getters MCAgents 6.2.0 added on its plugin class, so the whole
  server shares one model and key and a change in MCAgents applies without touching
  this file.
- **Any other value** is used as written: an OpenRouter model id such as
  `openrouter/free` for `model` (lower-cased on read), or an OpenRouter API key for
  `token`. Use this to run MCIdentitySkill on its own model or key while the rest of the
  server shares MCAgents'.
- **Fallback.** A missing or blank value counts as `global`. An MCAgents older than
  6.2.0 is asked through its provider's `getDefaultModel()` / `getServerApiKey()`,
  which hold the same values. Without MCAgents a `global` value resolves blank.

Other plugins read the resolved pair from `AbstractMCIdentitySkillPlugin#getAgentsModel()` and
`#getAgentsToken()`; `#getAgentsSettings()` returns the block as configured. On enable
the plugin logs `AI agent model: global (MCAgents)` or the explicit model. The key is
never logged.

## What is not configurable

* **The profession restriction itself.** It cannot be turned off. A build where
  skill items work regardless of profession is not a supported configuration.
* **Skill behaviour.** Cast behaviour is authored in MythicMobs' own
  configuration, not here.
