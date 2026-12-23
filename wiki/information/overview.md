# Project Overview

[← Back to README](../../README.md)

## Project identity

| | |
|---|---|
| **Platform** | [github.com](https://github.com) |
| **Organization** | [MCOriax](https://github.com/MCOriax) |
| **Repository** | [mcidentity-skill](https://github.com/MCOriax/mcidentity-skill) |
| **Website** | [mcengine.github.io/mcoriax/extension/skills](https://mcengine.github.io/mcoriax/extension/skills/) |

A standalone add-on plugin that adds profession-restricted skill items on top of
the core [MCIdentity](https://github.com/MCOriax/mcidentity) plugin. It supports
**SpigotMC**, **PaperMC**, and **Folia** from a single universal jar.

## What the plugin does

`MCIdentitySkills` owns everything about **skill items**: how they are created, how
their data is carried, and who is allowed to hold and cast them. It is
deliberately narrow — the core `MCIdentity` plugin keeps identity, stats, and
session management, and this add-on adds nothing to that data model.

## The two decisions that define the plugin

**1. Skill data lives on the item, not in a database.**

Every skill item stores its own data in the Minecraft `ItemStack` **Persistent
Data Container (PDC)**. There is no abilities table, no skills table, no schema,
and no migration. The item *is* the record: trade it, drop it, or move it between
worlds and its data travels with it. See [PDC layout](../reference/pdc.md).

**2. A skill item is bound to one profession.**

The PDC of every skill item carries a `profession` string. A player may only
equip or use the item when the MCIdentity profession they currently wear
matches it. See
[Profession Restriction](profession-restriction.md).

## Consequences

Because the item is the record, this plugin has properties the sibling add-ons do
not:

* No storage backend to configure and no schema to migrate.
* Items already in the wild carry the current PDC layout, so **layout changes are
  the highest-risk change in this repository** — old items must keep working.
* Item data is authored by whoever holds the item, so it is **untrusted input**
  and every read validates before it trusts.

## Where to go next

| Page | For |
|---|---|
| [Profession Restriction](profession-restriction.md) | Who may hold and cast an item. |
| [MythicMobs Integration](mythicmobs.md) | How skills actually cast. |
| [PDC Layout](../reference/pdc.md) | The exact keys and types on a skill item. |
| [Installation](../environments/installation.md) | Installing and building. |
