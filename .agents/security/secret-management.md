---
name: Secret Management
description: Rules for handling credentials used by the build and release process.
---

# Security: Secret Management

* This plugin has no runtime secrets. It connects to nothing: no database, no
  REST API, no telemetry.
* The only credentials in the repository are the GitHub Packages publishing
  credentials, read from the `GITHUB_ACTOR` and `GITHUB_TOKEN` environment
  variables. Never hardcode them, never commit them, and never echo them in a
  build log.
* Do not create a `.env.example`. Document environment variables in
  `wiki/environment.md` using placeholder values such as `your_github_token`.
* If a runtime integration ever needs a token, it belongs in `config.yml` read
  at enable time — never in a constant and never in a PDC value.
