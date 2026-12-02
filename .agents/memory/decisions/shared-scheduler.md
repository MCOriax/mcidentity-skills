---
name: Shared Scheduler Types Decision
description: Why add-ons share the core's scheduler interface types but keep their own Schedulers registry, and the linking trap behind EngineSchedulers.
---

# Decision: shared scheduler types

Rune, skill and cosmetic share `PlatformScheduler`, `PlatformTask` and `BukkitPlatformScheduler` from the core's `mcidentity-bukkit` (compileOnly, non-transitive, version in `mcidentity-core-version` in gradle.properties). Merged 2026-10-11 as rune #16, skill #21, cosmetic #19. Minimum core is now 4.2.0, the first release with those classes.

**Why the `Schedulers` registry is not shared:** it is a static bound to one Plugin instance so tasks are cancelled with the plugin that scheduled them. The core's static one would be overwritten if an add-on used it. Each add-on keeps its own; a test fails if any source imports the core's `Schedulers`.

**Why `EngineSchedulers` exists:** a class that returns a concrete scheduler typed as the core's `PlatformScheduler` makes the JVM load that interface while linking, so on an older core the engine plugin dies with NoClassDefFoundError before `onEnable` can print a clear message. Construction lives in a package-private factory so the plugin class links without the core types.

**How to apply:** keep the Folia scheduler class per add-on (sharing it needs reflection or publishing `platforms:foliamc`, not approved). Do not add core types to a signature of the engine plugin class itself. Add-on builds need a `read:packages` token or a local `publishToMavenLocal` of the core.
