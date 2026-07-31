# MCOriax Identity Skill Plugin

## Project Overview

* **Platform:** [github.com](https://github.com)
* **Organization:** [MCOriax](https://github.com/MCOriax)
* **Repository:** [mcidentity-skill](https://github.com/MCOriax/mcidentity-skill)
* **Documentation:** [mcoriax.github.io](https://mcoriax.github.io/)

A standalone add-on plugin that adds profession restricted skill items on top of
the core [MCIdentity](https://github.com/MCOriax/mcidentity) plugin. It supports
**SpigotMC, PaperMC, and Folia** from a single universal jar.

## 🌟 Overview

`MCIdentitySkill` owns everything about **skill items**: how they are created,
how their data is carried, and who is allowed to hold and cast them. It is
deliberately narrow — the core `MCIdentity` plugin keeps identity, stats, and
session management, and this add-on adds nothing to that data model.

Two decisions define the plugin:

* **Skill data lives on the item, not in a database.** Every skill item stores
  its own data in the Minecraft `ItemStack` **Persistent Data Container (PDC)**.
  There is no abilities table, no skills table, no schema, and no migration.
  The item *is* the record: trade it, drop it, or move it between worlds and its
  data travels with it.
* **A skill item is bound to one profession.** The PDC of every skill item
  carries a `profession` string. A player may only equip or use the item when
  the profession of their currently active MCIdentity identity matches it
  exactly. There is no wildcard and no partial match.

Skill *behaviour* — the damage, the particles, the cooldown mechanics, the
targeting — is not implemented here. It belongs to **MythicMobs**: the PDC
stores a MythicMobs skill ID, and casting an item simply asks MythicMobs to run
that skill for the player.

## 🔗 Requirements

- **Java 25** or newer (the Gradle build provisions its own JDK 25 toolchain).
- A **SpigotMC**, **PaperMC**, or **Folia** server (build `26.2.x` API line).
- **[MCIdentity](https://github.com/MCOriax/mcidentity) 3.0.0 or newer** — a hard
  dependency. It owns the active profession every skill item is checked against.
  `3.0.0` is the release that removed the core plugin's own ability system, so
  it is the first version where skills belong here and nowhere else.
- **[MythicMobs](https://www.mythicmobs.net/)** — a hard dependency. It owns and
  executes every skill behaviour this plugin triggers.
- A database records only **which item an identity has equipped in which slot**,
  stored as Base64. A skill item still carries its own data in its persistent
  data container, so an item that is merely carried, traded, or dropped needs no
  database at all.
- This repository is a plugin extension for those servers — it is not a
  standalone application.

## 📚 Documentation

Detailed documentation lives in the [`wiki/`](wiki/) directory and on the
project website: **<https://mcoriax.github.io/>**

- [`wiki/requirements.md`](wiki/requirements.md) — What the plugin must do.
- [`wiki/system.md`](wiki/system.md) — Module layout and the PDC architecture.
- [`wiki/pdc.md`](wiki/pdc.md) — Every PDC key written onto a skill item.
- [`wiki/professions.md`](wiki/professions.md) — How the profession restriction is enforced.
- [`wiki/mythicmobs.md`](wiki/mythicmobs.md) — How skills reach MythicMobs.
- [`wiki/commands.md`](wiki/commands.md) — Commands and permissions.
- [`wiki/api.md`](wiki/api.md) — Developer API for integrating plugins.
- [`wiki/installation.md`](wiki/installation.md) — Installing and building.
- [`wiki/environment.md`](wiki/environment.md) — Configuration and environment variables.
- [`wiki/testing.md`](wiki/testing.md) — Running the unit test suite.
