# Changelog — 0.4.0

**Released:** 2026-10-25

Builds against the Minecraft 26.3 server APIs, reuses the core plugin's central-server
transport and scheduler types instead of carrying copies, lets a player ask an MCAgents AI
about their own equipped skills, and releases through the shared `MCEngine/actions`
workflows, which publish only after a `release/{version}` pull request merges. Server
owners: MCIdentity **4.2.0** or newer is now required (4.7.0 or newer for the `central`
database type), and the server must be on the 26.3 API line.

## Added

- `tools` module (`mcidentity-skill-tools`, package `io.github.mcoriax.mcidentityskill.tools`)
  with two read-only, self-only MCAgents tools: `get_my_equipped_skills` and
  `get_my_skill_cooldowns`. Callers that are not an online player are refused. The module
  is shaded into the engine jar only and is not published.
- `MCAgentsToolRegistrar` and `BukkitSkillToolPort` (`bukkit`, package `bridge.mcagents`)
  bind the tools to MCAgents by reflection on enable; MCAgents is a `softdepend` in every
  `plugin.yml`.
- `wiki/reference/ai-tools.md` — what the tools return and who can use them.
- `EngineSchedulers` (`platforms/engine`), `SharedSchedulerTest`, `EnginePluginLinkingTest`
  and `MCIdentitySkillCentralServerTest`.
- `.github/workflows/publish.yml` and `release.yml`, thin callers of the shared workflows
  in `MCEngine/actions`. Publish runs only when a pull request from a `release/{version}`
  branch merges to `master`, and fails when `{version}` is not the merged
  `project-version`; `workflow_dispatch` on `master` retries. Release follows Publish runs
  on `release/**` and `master`, grants `packages: read`, and attaches
  `MCIdentitySkill-{version}.jar`.
- `.agents/memory/decisions/shared-scheduler.md` and
  `.agents/memory/tasks/plugin-unification.md`.

## Changed

- The spigotmc, papermc and foliamc platforms compile against the Minecraft 26.3 APIs
  (spigot `26.3-R0.1-SNAPSHOT`, paper `26.3.build`, folia `26.3.build.5-alpha`, as Folia
  has no stable 26.3 build yet).
- `MCIdentitySkillCentralServer` (`common`) delegates its HTTP transport to the core's
  `CentralHttpClient`, compiled `compileOnly` against core `mcidentity-core-version`
  `4.7.0` and resolved from the core plugin at runtime. On an older core the `central`
  backend refuses with a clear message.
- The platform plugins schedule through the core's `PlatformScheduler`, `PlatformTask`
  and `BukkitPlatformScheduler` from `mcidentity-bukkit` (`compileOnly`, never shaded).
  The `Schedulers` registry stays this plugin's own. The minimum core version rises from
  3.0.0 to 4.2.0; on an older core the plugin logs a severe message and disables itself.

## Removed

- The add-on's own copies of `PlatformScheduler`, `PlatformTask` and
  `BukkitPlatformScheduler` in `bukkit/.../scheduler/`.
- The add-on's own HTTP transport code in `MCIdentitySkillCentralServer`.
