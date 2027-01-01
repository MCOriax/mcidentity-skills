# Changelog: 0.20.0

**Released:** 2027-01-01

Professions left the MCIdentity core, so MCIdentitySkills now reads the worn profession from MCIdentityProfessions.

## Changed

- Needs MCIdentity 9.0.0 or newer and MCIdentityProfessions 0.1.0 or newer, which is now a hard dependency.

## Upgrading

Stop the server, update MCIdentity, add MCIdentityProfessions, replace this jar and start the server. Equipped skills stay.
