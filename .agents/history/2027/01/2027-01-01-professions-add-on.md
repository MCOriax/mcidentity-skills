---
name: Depend on MCIdentityProfessions
description: The profession system left the core, so skill items are checked against MCIdentityProfessions.
tags:
  - agents/history
date: 2027-01-01
---

# Depend on MCIdentityProfessions

MCIdentity 9.0.0 holds only the identity system. Professions are in MCIdentityProfessions.

- Skill items are restricted by profession, so MCIdentityProfessions is a hard dependency.
- The worn profession comes from `MCIdentityProfessionsProvider#getActiveProfession`.
- `common` compiles against `mcidentity-common` 9.0.0, `bukkit` against `mcidentity-professions-bukkit` 0.1.0.
- Version 0.20.0.

## Verification

- Not built with Gradle on Java 25 and not run on a live server.
