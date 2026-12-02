---
name: Dependency Supply Chain
description: Supply chain rules for the plugin's dependencies and the shaded engine jar.
---

# Security: Dependency Supply Chain

## Rules

* Add a dependency only when it is genuinely needed. This plugin's runtime
  dependency list is deliberately near-empty: two server plugins and the
  platform API.
* Resolve dependencies only from the declared repositories: Maven Central, the
  SpigotMC and PaperMC repositories, and the Lumine repository for MythicMobs.
* Pin versions explicitly. Avoid dynamic version ranges in published modules so
  a build is reproducible.
* Review what the shaded engine jar actually contains after a dependency change;
  nothing beyond this project's own modules should be inside it.
* Never vendor a copy of MythicMobs or MCIdentity classes into this repository.
