---
name: Secret Management
description: Where MCIdentitySkill's database credentials, central server token and build credentials come from, and how they must never leak.
---

# Secret Management

* Database credentials and `central_server.token` live in `config.yml` and are read at
  enable time by `StorageSettingsReader`. Never hardcode them and never commit a filled-in
  config.
* Never log a connection string, a password or a bearer token.
* Build and publish credentials are `GITHUB_ACTOR` and `GITHUB_TOKEN`, read from the
  environment ([`../dependencies/gradle-multi-project-rules.md`](../dependencies/gradle-multi-project-rules.md)).
* A secret never goes into a constant or a PDC value. Environment variables are documented
  on the page named in [`../rules/documentation-placement.md`](../rules/documentation-placement.md).
