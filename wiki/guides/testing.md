# Testing

## Running the suite

```bash
./gradlew test
```

Or a single module:

```bash
./gradlew :common:test
```

The full build, including the shaded universal jar, runs with:

```bash
./gradlew build
```

## What is tested where

| Module | Coverage |
|---|---|
| `common` | Profession matching and the access policy — the plugin's core rule, in pure Java. |
| `bukkit` | The PDC codec round trip and its handling of malformed item data, the menu slot layout, the place refusal, and the equip rules — including the base `player` identity being refused before storage is touched, an item carrying no skill code being refused, and one skill code matching across spellings; and the `agents` block — `global` and blank values deferring to MCAgents, explicit values used as written (`AgentsSettingsTest`); and the permission gate — every `/skill` subcommand refused before its handler runs without its own node, one subcommand's node enough without the `.admin` parent (`MCIdentitySkillCommandTest`), and completion offering only the subcommands the sender holds (`MCIdentitySkillTabCompleterTest`). |
| `platforms:spigotmc` | The plugin entry point contract, and the permission defaults every platform's `plugin.yml` declares — one player facing node, every subcommand an operator's. |
| `platforms:*` | Structural contract of each entry point: a concrete public `JavaPlugin` with lifecycle hooks. |

## Why no server is booted

The restriction decision lives in `common` as pure Java, so it can be exercised
directly with a stubbed profession source — no server, no MCIdentity, and no
MythicMobs installation required. Tests that need Bukkit value types mock them
rather than starting a server.

## What a change must add

* A change to the restriction rule needs a test that fails without it.
* A new PDC field needs three tests: the round trip, the absent-key fallback,
  and a malformed value.
* A new platform needs the entry point structure test.
