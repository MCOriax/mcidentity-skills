# Installation

## Server requirements

* **Java 25** or newer.
* A **SpigotMC**, **PaperMC**, or **Folia** server on the `26.3.x` API line.
* **MCIdentity 5.0.0 or newer** installed and enabled — a hard dependency.
  `5.0.0` is the first release where a player wears a profession and owns
  their skills by their own UUID; on an older core this plugin logs an error
  and disables itself.
  The `central` database type needs **MCIdentity 4.7.0 or newer**, which supplies
  its HTTP transport.
* **MythicMobs** — optional, but needed to cast skills. Without it the plugin
  loads and writes its config, and every skill cast is refused.
* **MCAgents** — optional. When present, the plugin registers read-only AI tools
  with it; see [AI Tools](../reference/ai-tools.md).

No database is required, because the plugin has none.

## Installing

1. Place `MCIdentitySkill-<version>.jar` into the server's `plugins/` folder,
   alongside MCIdentity and MythicMobs.
2. Start the server once. The plugin writes `plugins/MCIdentitySkill/config.yml`
   and then disables itself, because `enable` defaults to `false`.
3. Set `enable: true` in that file.
4. Restart the server.

The same universal jar runs on all three platforms; the server type is detected
at enable time.

## What happens if a dependency is missing

Without **MCIdentity** the server does not load the plugin, and an older core
makes it log a severe message and disable itself. It never falls back to
allowing skill items without a profession check.

Without **MythicMobs** the plugin loads, writes its data folder, and logs a
warning. Every skill cast is refused until MythicMobs is installed.

## Building from source

```bash
./gradlew build
```

The Gradle toolchain downloads its own JDK 25, so no local Java 25 install is
needed. The universal jar is produced by the `platforms:engine` module and
copied into the root `build/` directory.

The build compiles against the core plugin's published `common` module from GitHub
Packages, which needs `GITHUB_ACTOR` and `GITHUB_TOKEN` in the environment (a token
with `read:packages`). Offline, run `./gradlew publishToMavenLocal` in the
MCIdentity checkout first and add `mavenLocal()` through a Gradle init script.

To copy the built jar straight into a test server, set `ENGINE_PLUGIN_JAR_PATH`
to that server's `plugins/` folder before building — see
[`environment.md`](env.md).
