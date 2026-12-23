# Changelog — 0.10.0

**Released:** 2026-12-23

The plugin is now called **MCIdentitySkills**. It needs MCLibs and MCIdentity 6.0.0, and
equipping no longer loses, copies or replaces skills. Commands, permissions, settings and
stored data are unchanged, but the data folder has a new name: read **Upgrading** first.

## Added

- An equip can be refused with three new messages: the item left the main hand, another
  equip has not finished, or the storage did not answer.

## Changed

- The plugin name, the jar and the data folder are `MCIdentitySkills`. Skill items keep
  working, because their stored data does not depend on the name any more.
- MCIdentitySkills needs the MCLibs plugin and MCIdentity 6.0.0. The AI tools and `global`
  AI settings need MCAgents 7.0.0 or newer.
- An unknown `database.type` disables the plugin with a message. Before, it used SQLite. A
  `central_server.url` that does not start with `http://` or `https://` does the same.
- When the database cannot be reached at startup, the plugin tries again until it can.
- The menu does not open when the equipped skills cannot be read. Before, it showed empty
  slots.
- For developers: `IMCIdentitySkillDB#setEquippedSkill` is now `equipSkill`, which only
  fills a free slot, and a failed storage call fails its future. Cancelling is part of
  `MCIdentitySkillEvent`.

## Removed

- The `agents.model` key of old `config.yml` files is no longer read. Use `agents.text`.
- The unused skill type registry (`SkillType`, `createSkill`, `getSkills`). New databases
  have no `identity_skills` table; an existing one is left alone.
- From `mcidentity-skill-bukkit`: `AbstractMCIdentitySkillPlugin` (the plugin class is now
  `MCIdentitySkillsPlugin`), the `scheduler`, `config` and `identity` packages,
  `HardDependencies`, `OpenSkillGui` (now `SkillMenu`) and `Messages` (use the MCLibs one).
- From `mcidentity-skill-common`: `MCIdentitySkillStorageProvider` and
  `MCIdentitySkillStorageManager` (use `SkillStorageFactory`).
- The `exportJar` task and `ENGINE_PLUGIN_JAR_PATH`. Take the jar from the GitHub release
  or from `platforms/engine/build/libs/`.

## Fixed

- Two equips at the same moment could put one skill into two slots, or replace a skill in
  a filled slot.
- A failed storage write used up the skill item. The player now gets it back.
- Moving or dropping the item while it was being stored could copy it.
- An item of another profession could be equipped while it was already in the hand.
- PostgreSQL used the `database.mysql` settings. It now reads `database.postgresql`.
- `/skill give` reports problems to whoever ran it instead of the target, and drops an item
  that does not fit into the inventory instead of losing it.
- Stopping the server waits for skills that are still being stored.

## Upgrading

1. Install MCLibs 0.1.0 or newer and MCIdentity 6.0.0 or newer.
2. Stop the server and remove the old `MCIdentitySkill` jar.
3. Rename the folder `plugins/MCIdentitySkill` to `plugins/MCIdentitySkills`. Without this
   step the plugin starts with a new, disabled configuration and does not see the SQLite
   file with the equipped skills.
4. If `config.yml` has `database.type: postgresql`, put the connection details under
   `database.postgresql`. If it still has `agents.model`, move its value to `agents.text`.
5. Put the new jar into `plugins/` and start the server. Skill items keep working.
6. A plugin that names `MCIdentitySkill` under `depend` or `softdepend` must name
   `MCIdentitySkills` instead.

The central server does not accept items as long as skill items yet, so equipping with
`database.type: central` fails and the player keeps the item. Use a shared MySQL,
PostgreSQL or MongoDB database instead.
