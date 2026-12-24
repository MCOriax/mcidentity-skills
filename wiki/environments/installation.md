# Installation

## Server requirements

* **Java 25** or newer.
* A **SpigotMC**, **PaperMC**, or **Folia** server on the `26.3` or `26.4` API line.
* **MCLibs 0.5.0 or newer** and **MCIdentity 7.0.0 or newer** — hard dependencies. On
  an older MCIdentity the plugin logs an error and disables itself.
* **MythicMobs** — optional, but needed to cast skills. Without it the plugin
  loads and writes its config, and every skill cast is refused.
* **MCAgents** — optional. When present, the plugin registers read-only AI tools
  with it; see [AI Tools](../reference/ai-tools.md).

No database server is required: equipped skills go to a local SQLite file unless
`database.type` names another storage.

## Installing

1. Place `MCIdentitySkills-<version>.jar` into the server's `plugins/` folder,
   alongside MCIdentity and MythicMobs.
2. Start the server once. The plugin writes `plugins/MCIdentitySkills/config.yml`
   and then disables itself, because `enable` defaults to `false`.
3. Set `enable: true` in that file.
4. Restart the server.

The same universal jar runs on all three platforms; the server type is detected
at enable time.

Upgrading from MCIdentitySkill 0.9.1 or older: follow the
[0.10.0 changelog](../logs/0/10/0/CHANGELOG.md), because the data folder has a new name.

## What happens if a dependency is missing

Without **MCLibs** or **MCIdentity** the server does not load the plugin, and an older
MCIdentity makes it log a severe message and disable itself. It never falls back to
allowing skill items without a profession check.

Without **MythicMobs** the plugin loads, writes its data folder, and logs a
warning. Every skill cast is refused until MythicMobs is installed.

## Building from source

```bash
./gradlew build
```

The Gradle toolchain downloads its own JDK 25, so no local Java 25 install is
needed. The universal jar is `platforms/engine/build/libs/MCIdentitySkills-<version>.jar`.

The build compiles against the published MCIdentity and MCLibs libraries from GitHub
Packages, which needs `GITHUB_ACTOR` and `GITHUB_TOKEN` in the environment (a token
with `read:packages`). Offline, run `./gradlew publishToMavenLocal` in the
MCIdentity and MCLibs checkouts first and add `mavenLocal()` through a Gradle init script.
