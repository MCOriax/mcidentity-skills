---
name: 2026-12-23 Rename Repository
description: The repository and the published artifacts are named mcidentity-skills, released as 0.11.0.
tags:
  - agents/history
  - area/build
date: 2026-12-23
---

# 2026-12-23 Rename Repository

## Summary

The owner renamed the GitHub repository from `mcidentity-skill` to `mcidentity-skills`, matching the plugin name. The build and the docs follow.

## Changes

- `gradle.properties` and `settings.gradle`: `git-repository` and `rootProject.name` are `mcidentity-skills`, so the artifacts are `mcidentity-skills-api`, `-common` and `-bukkit` in the new package repository. Version 0.11.0.
- `wiki/`, `AGENTS.md` and `.agents/`: the new name. History records and old changelogs keep the old one.
- `known-issues.md`: central servers from 0.8.1 store whole skill items, so that limit is gone; the slot race stays.
- Kept: Java packages, item key namespace, storage names, commands, permissions and the data folder.
