---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the mcidentity-skill repository.
tags:
  - agents/state
updated: 2026-12-22
---

# Known Issues

## No pull request build in CI ^no-pr-ci

- **Where:** `.github/workflows/`
- **Symptom:** Only `publish.yml` and `release.yml` exist, so nothing builds or tests a pull request.
- **Workaround:** Run the gates locally ([[ci-pipeline]]).
- **Evidence:** [[ci-pipeline]]
