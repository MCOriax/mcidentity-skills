---
name: 0006 Shared Code from MCLibs and MCIdentity
description: The scheduler, messages, agent contract, storage worker, central client and profession lookup come from the MCLibs and MCIdentity plugins instead of copies.
tags:
  - agents/decision
  - area/architecture
date: 2026-12-22
status: accepted
related:
  - "[[hard-dependencies]]"
  - "[[mcidentity-integration]]"
  - "[[0001-share-the-core-scheduler-types]]"
---

# 0006 Shared Code from MCLibs and MCIdentity

## Context

MCIdentity 6.0.0 removed the scheduler types this plugin took from it and moved to MCLibs. This plugin also carried its own copies of the worker pool, the settings reader, the agent settings and the reflective bindings to MCIdentity and MCAgents.

## Decision

MCLibs and MCIdentity 6.0.0 are required plugins, compiled against and never shaded. MCLibs supplies `PlatformScheduler`, `Messages`, the agent settings and the `AgentService` contract. MCIdentity supplies `DatabaseWorker`, `CentralStorageClient`, `DatabaseOptions`, `StorageRetry` and `MCIdentityManager.getActiveProfession`, called directly instead of by reflection.

## Consequences

- Decision 0001 no longer holds: there is no core scheduler type and no `Schedulers` registry here.
- An MCIdentity older than 6.0.0 makes the plugin disable itself with one message.
- The published classes that were copies are gone, so a plugin that used them moves to MCLibs.
- `ItemStackSerializer` stays here, because MCLibs has no item serializer.

## Evidence

- `bukkit/build.gradle`, `common/build.gradle`, `tools/build.gradle`
- `platforms/engine/src/main/resources/plugin.yml`
- [[2026-12-22-optimize-plugin]]
