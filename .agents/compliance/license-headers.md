---
name: License Headers
description: License and attribution rules for source files in this repository.
---

# Compliance: License Headers

* Retain any existing SPDX tag or license header when editing a file. Never
  strip one to reduce a diff.
* New source files follow whatever header convention the surrounding module
  already uses; do not introduce a second style.
* MythicMobs and the platform APIs are compile-only dependencies and are never
  redistributed by this project, so their licenses impose no obligation on the
  shaded engine jar. Confirm that stays true after any dependency change.
* Do not copy source from `mcoriax/mcidentity` into this repository. If logic
  genuinely needs to be shared, depend on the published artifact instead.
