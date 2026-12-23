---
name: 0005 Adopt the Shared Gradle Convention Plugin
description: The root build applies io.github.mcengine.build-logic instead of copied build logic.
tags:
  - agents/decision
  - area/build
date: 2026-11-08
status: accepted
related:
  - "[[gradle-multi-project-rules]]"
  - "[[2026-11-08-gradle-plugin-adoption]]"
---

# 0005 Adopt the Shared Gradle Convention Plugin

## Context

The root `build.gradle` carried build logic copied from sibling plugins.

## Decision

The root `build.gradle` applies `io.github.mcengine.build-logic` and sets only what differs in `mcengineBuild { }`. Since version 0.3.0 the plugin also brings Shadow, the server APIs and JUnit, so nothing is pinned here.

## Consequences

- Group, version, Java toolchain, publishing and Shadow wiring come from the plugin.
- The plugin comes from the Gradle Plugin Portal and needs no login. Builds still need `GITHUB_ACTOR` and `GITHUB_TOKEN` for the MCIdentity artifacts.

## Evidence

- `build.gradle`, `settings.gradle`
- [[2026-11-08-gradle-plugin-adoption]]
