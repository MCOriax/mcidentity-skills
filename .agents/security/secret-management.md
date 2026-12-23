---
name: Secret Management
description: Where MCIdentitySkills's database credentials, central server token and build credentials come from, and how they must never leak.
tags:
  - agents/domain
  - area/security
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - bukkit/
  - gradle.properties
updated: 2026-12-22
---

# Secret Management

* Database credentials and `central_server.token` live in `config.yml` and are read at
  enable time by MCIdentity's `DatabaseOptions`. Never hardcode them and never commit a filled-in
  config.
* Never log a connection string, a password or a bearer token.
* Build and publish credentials are `GITHUB_ACTOR` and `GITHUB_TOKEN`, read from the
  environment ([[gradle-multi-project-rules]]).
* A secret never goes into a constant or a PDC value. Environment variables are documented
  on the page named in [[documentation-placement]].
