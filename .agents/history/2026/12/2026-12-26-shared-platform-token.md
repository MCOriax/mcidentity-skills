---
name: Shared Platform Token
description: The version check takes its token from the shared table of MCLibs, so this plugin has no setting for it.
tags:
  - agents/history
date: 2026-12-26
---

# Shared Platform Token

- `version_check.token` left `settings.yml`. `/mclibs token set github global` counts for every plugin.
- MCLibs 0.13.0 is the minimum, because older versions read the setting.
