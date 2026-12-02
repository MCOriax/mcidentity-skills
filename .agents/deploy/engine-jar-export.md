---
name: Engine Jar Export
description: Building and exporting the universal shaded plugin jar to a test server.
---

# Deploy: Engine Jar Export

The universal jar built by `platforms:engine` is the only artifact server owners
install. It carries the Folia scheduler and picks the right scheduler at enable
time; the shared scheduler types and the classic Bukkit scheduler come from the
core plugin.

## Procedure

1. Build the project. The engine module's `shadowJar` runs as part of `build`.
2. `exportJar` copies the shaded jar into the root build directory, and — when
   `ENGINE_PLUGIN_JAR_PATH` points at a plugins folder — into that folder,
   deleting older jars of this project first.
3. The target server must already have MCIdentity and MythicMobs installed;
   without them the plugin refuses to enable.

## Checks before shipping

* The jar contains exactly one `plugin.yml`, the engine's.
* No MythicMobs, Bukkit, Paper, Folia, or MCIdentity classes are inside it.
* The `depend` list still names both hard dependencies.
