---
name: folia-compatibility-check
description: Review template for finding region-threading violations in a change.
---

# Prompt: Folia Compatibility Check

Use this template when reviewing a change that touches items, inventories, or
scheduling.

```text
Review the diff for Folia region-threading violations.

For each changed file, answer:
1. Does it read or write an ItemStack, ItemMeta, PDC, or inventory?
2. If so, on which thread does that code run? Prove it from the call site —
   an event handler runs on the owning region thread; a callback from an async
   task does not.
3. Is any deferred item write wrapped in Schedulers.runForEntity(player, ...)?
4. Does anything reference a Bukkit scheduler, Bukkit.getScheduler(), or
   Bukkit.getOnlinePlayers() directly instead of the PlatformScheduler?
5. Does anything block: a sleep, a join, a get() on a future, or a lock held
   across a call into MythicMobs?

Report each violation with the file, the line, and the correct scheduling call.
```
