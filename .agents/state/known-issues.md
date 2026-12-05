---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the mcidentity-skill repository.
tags:
  - agents/state
updated: 2026-12-05
---

# Known Issues

## Skill-type registry is unused at runtime ^unused-skill-registry

- **Where:** `identity_skills` table and `IMCIdentitySkillDB#createSkill` and `#getSkills`
- **Symptom:** The registry exists in the schema and every backend, but no plugin code calls it. Only the backend tests do.
- **Workaround:** Do not treat it as the source of a skill's definition ([[pdc-storage]]).
- **Evidence:** [[pdc-storage]]

## No pull request build in CI ^no-pr-ci

- **Where:** `.github/workflows/`
- **Symptom:** Only `publish.yml` and `release.yml` exist, so nothing builds or tests a pull request.
- **Workaround:** Run the gates locally ([[ci-pipeline]]).
- **Evidence:** [[ci-pipeline]]
