# MCIdentitySkills

A standalone add-on that adds profession-restricted skill items on top of
[MCIdentityProfessions](https://github.com/MCOriax/mcidentity-professions) and the MCIdentity core, supporting
**SpigotMC**, **PaperMC**, and **Folia** from a single universal jar.

Two decisions define the plugin: a skill's data lives on the item's Persistent Data
Container, and every skill item is bound to exactly one profession.

## Key features

- Skill data carried in the `ItemStack` PDC.
- Ten permanent skill slots per player, stored in SQLite, MySQL, PostgreSQL, MongoDB or
  on the central server.
- Items are usable only while the holder's worn profession matches the item's
  profession.
- Skill casting through MythicMobs, confined behind a single bridge.
- Its own `/skill` command.
- Optional read-only AI tools for MCAgents — see [AI Tools](wiki/reference/ai-tools.md).
- Fails closed on restriction checks and soft on skill execution.

## Quick start

```bash
./gradlew build                            # compile every module and run tests
./gradlew :bukkit:shadowJar      # build the universal shaded jar
```

Put the jar from `build/libs/` into `plugins/` with MCLibs 0.20.0 or newer,
MCIdentity 9.0.0 and MCIdentityProfessions 0.1.0 or newer, and restart. See
[Installation](wiki/environments/installation.md).

## Ask the AI

`/skill ask <text>` asks the AI one question, and `/skill chat` starts a conversation. The AI gets only the tools of MCIdentitySkills that you
may use, so an answer costs few tokens. Operators can change settings this way too. It needs MCAgents and MCAgentsChat. See
[Ask the AI](wiki/reference/commands.md#ask-the-ai) and [the settings](wiki/environments/env.md).

## Documentation

- [Project Overview](wiki/information/overview.md) — the two decisions that
  define the plugin.
- [PDC Layout](wiki/reference/pdc.md) — the exact keys and types on a skill item.
- [Equipped Skill Storage](wiki/reference/equipped-skill-storage.md) — the table and the backends.
- [Commands](wiki/reference/commands.md) — `/skill` and the permission nodes.
- [Installation](wiki/environments/installation.md) — installing and building.

The website page is <https://mcengine.github.io/mcoriax/extension/skills/>.

## Developer API

Other plugins use `MCIdentitySkillsProvider` from Bukkit's services manager, and can add their
own skills with `registerSkill`. See [Developer API](wiki/reference/api.md).

## Skills

`skills/` holds one `SKILL.md` for each job another plugin has with MCIdentitySkills.
`.agents/skills/` holds the ones for changing this repository.

## Working with agents

[`AGENTS.md`](AGENTS.md) is the entry point for agents working in this repository.

## License

MCIdentitySkills is open core. You may use, change and sell it under the
[MCOriax Open Core License](LICENSE), which is the MIT License with one added condition: if
you build on it, fork it, distribute it or sell it, say where the original comes from and
link to <https://github.com/MCOriax/mcidentity-skills>.
[Read what this means](https://mcengine.github.io/license/).
