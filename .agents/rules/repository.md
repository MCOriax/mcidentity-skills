---
name: repository-rules
description: Rules specific to the MCIdentitySkill add-on plugin repository.
---

# Repository-specific rules — mcidentity-skill

This repository is the **MCIdentitySkill Minecraft plugin**: a Gradle
multi-project build (`api`, `common`, `bukkit`, `platforms:*`) that ships
profession restricted skill items across SpigotMC, PaperMC, and Folia. It is an
**add-on** to the core MCIdentity plugin, not a fork of it. Read
[`../../wiki/information/architecture.md`](../../wiki/information/architecture.md)
for the module and package layout before making changes.

## Instruction set mode

This repository is a **Mode B consumer**. The shared instruction set — branching, commits,
pull requests, the task workflow, the creators, the directory architecture — is served by
the `lxagents-agents-base` MCP connector and addressed as `agents://{folder}/{file}.md`.
Nothing shared is copied here, and the override table in
[`../index/root-index.md`](../index/root-index.md) is empty by design.

## Build and test commands

| Command | Purpose |
|---|---|
| `./gradlew build` | Compile every module and run the test suite. |
| `./gradlew :common:test` | Run the data-layer tests. |
| `./gradlew :platforms:engine:shadowJar` | Build the universal shaded jar. |

The Gradle wrapper is committed; never invoke a system-installed `gradle`.

## Rules

* **Equipped skills are stored; skill definitions are not.** The database holds
  one thing: which skill item an identity has equipped in which slot, keyed by
  identity UUID and serialised to Base64. A skill's own definition — its code,
  profession, cooldown, and texture — still lives in the item's persistent data
  container and must never be moved into a table. There is no skills registry,
  and reintroducing one would put the item and a row in a position to disagree.
* **An equipped skill is permanent.** A player may fill an empty slot and may
  never empty a filled one. The check lives in `SkillEquipService`, not in the
  menu, so a future command or API caller inherits the guarantee. Only an
  administrator has a path to clearing a slot, and it exists to fix a bad row
  rather than to take a skill off.
* **The menu mirrors MCIdentityRune.** Same size, same close button, same ten
  positions in the same order. `SkillGuiLayoutTest` asserts the positions
  literally so the two menus cannot silently drift apart.

* **No storage.** Skill data lives in the item's Persistent Data Container and
  nowhere else. Never add a database, a schema, a cache of skill records, or a
  flat file store. See
  [`../architecture/pdc-storage.md`](../architecture/pdc-storage.md).
* **No behaviour.** MythicMobs implements every skill effect. This plugin
  resolves a skill ID and asks MythicMobs to cast it. See
  [`../knowledge/mythicmobs-integration.md`](../knowledge/mythicmobs-integration.md).
* **Profession restriction is strict.** A skill item is usable only while the
  holder's active MCIdentity profession matches the item's `profession` exactly.
  Deny on any doubt. See
  [`../knowledge/profession-restriction.md`](../knowledge/profession-restriction.md).
* **Module boundaries.** Keep `api` and `common` pure Java; confine platform
  types to `bukkit` and `platforms:*`. See
  [`../architecture/module-isolation.md`](../architecture/module-isolation.md).
* **Async + Folia.** Never block the game thread; route item and inventory work
  through the `PlatformScheduler`. See
  [`../performance/async-first-policy.md`](../performance/async-first-policy.md).
* **Bottom-up changes.** Define contracts in `api` before implementing in
  `common`/`bukkit`. See
  [`../planning/feature-implementation-steps.md`](../planning/feature-implementation-steps.md).
* **Docs and index.** Keep the `wiki/` pages current with any structural or
  user-facing change, and update the index that owns the changed scope in the
  same commit. See `{shared}/creators/index-creator.md`.
* **Versions.** Never edit `project-version` in `gradle.properties` on your own
  initiative. See `{shared}/rules/versioning.md`.
