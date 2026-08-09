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

## What is not configurable

* **The profession restriction itself.** It cannot be turned off. A build where
  skill items work regardless of profession is not a supported configuration.
* **Skill behaviour.** Cast behaviour is authored in MythicMobs' own
  configuration, not here.
