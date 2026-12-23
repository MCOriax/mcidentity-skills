# MCIdentitySkills

A standalone add-on that adds profession-restricted skill items on top of the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin, supporting
**SpigotMC**, **PaperMC**, and **Folia** from a single universal jar.

Two decisions define the plugin: skill data lives on the item's Persistent Data
Container rather than in a database, and every skill item is bound to exactly one
profession.

## Key features

- Skill data carried in the `ItemStack` PDC — no table, no schema, no migration.
- Items are usable only while the holder's worn profession matches the item's
  profession.
- Skill casting through MythicMobs, confined behind a single bridge.
- Its own `/skill` command.
- Optional read-only AI tools for MCAgents — see [AI Tools](wiki/reference/ai-tools.md).
- Fails closed on restriction checks and soft on skill execution.

## Quick start

```bash
./gradlew build                            # compile every module and run tests
./gradlew :platforms:engine:shadowJar      # build the universal shaded jar
```

Drop the resulting jar into `plugins/` alongside MCIdentity and restart.

## Documentation

The full map is [`.agents/index/project-wiki-index.md`](.agents/index/project-wiki-index.md).

Start here:

- [Project Overview](wiki/information/overview.md) — the two decisions that
  define the plugin.
- [PDC Layout](wiki/reference/pdc.md) — the exact keys and types on a skill item.
- [Installation](wiki/environments/installation.md) — installing and building.

The website page is <https://mcengine.github.io/mcoriax/extension/skills/>.

## Working with agents

[`AGENTS.md`](AGENTS.md) is the entry point for agents working in this repository. The
shared conventions it routes to are served by the `lxagents-agents-base` MCP connector and
are not copied into this repository.

## License

See [`LICENSE`](LICENSE).
