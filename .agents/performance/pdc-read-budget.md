---
name: pdc-read-budget
description: Guidance on how often and where skill item PDC reads may happen.
---

# Performance: PDC Read Budget

Reading a persistent data container is cheap but not free: it deserializes the
item's `ItemMeta`. On a busy server the difference between one read per action
and one read per handler is measurable.

## Rules

* Read once per action, at the entry point of the check, and pass the parsed
  model down. Helpers take the parsed value, never the raw `ItemStack`.
* Bail out on the cheapest test first: no `ItemMeta`, no PDC keys, not a skill
  item — return before touching anything else.
* Never read the PDC inside a per-tick task, a movement handler, or a loop over
  the whole inventory. Restriction checks are event-driven: equip, use, and
  inventory interaction only.
* Do not cache parsed skill data against a player or identity. Caching is what
  the database architecture did; the item is authoritative and can change
  between ticks.
