---
name: mcidentityskills-equip-skill
description: Lets another plugin equip the skill item a player holds into a skill slot of MCIdentitySkills. Use it when your own menu or command changes the equipped skills of a player.
metadata:
  tags: agents/skill plugin/mcidentityskills
  updated: "2027-01-01"
---

# Equip a Skill

Moves the skill item in a player's main hand into a free slot, 1 to 10. It cannot be undone: there is no way to empty or replace a slot.

## When to Use

- Your menu, NPC or command lets a player equip a skill.

## Prerequisites

- Java 25, a plugin for SpigotMC, PaperMC or Folia, and MCIdentitySkills 0.20.0 on the server with MCLibs, MCIdentity 9.0.0 and MCIdentityProfessions 0.1.0 or newer.
- `plugin.yml` of your plugin:

```yaml
softdepend: [MCLibs, MCIdentity, MCIdentityProfessions, MCIdentitySkills]
```

- `build.gradle` of your plugin, next to your server API. `GITHUB_ACTOR` and `GITHUB_TOKEN` hold a GitHub account and a token that can read packages.

```groovy
repositories {
    ['MCOriax/mcidentity-skills', 'MCEngine/mclibs'].each { name ->
        maven {
            url = "https://maven.pkg.github.com/${name}"
            credentials {
                username = System.getenv('GITHUB_ACTOR')
                password = System.getenv('GITHUB_TOKEN')
            }
        }
    }
}

dependencies {
    compileOnly 'io.github.mcoriax:mcidentity-skills-api:0.21.0'
    compileOnly 'io.github.mcoriax:mcidentity-skills-common:0.21.0'
}
```

- Never shade these libraries. The server already runs them.

## Steps

1. Add this class:

   ```java
   package com.example.yourplugin;

   import io.github.mcoriax.mcidentityskills.api.model.EquipResult;
   import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;

   import org.bukkit.Bukkit;

   import java.util.UUID;
   import java.util.concurrent.CompletableFuture;

   public final class Equips {

       /** @return a future with true when the held skill is now in the slot */
       public CompletableFuture<Boolean> equipHeld(UUID playerUuid, int slot) {
           MCIdentitySkillsProvider skills = skills();
           return skills == null ? CompletableFuture.completedFuture(false)
                   : skills.equipHeldSkill(playerUuid, slot).thenApply(result -> result == EquipResult.EQUIPPED);
       }

       /** The API of MCIdentitySkills, or null on a server without it. */
       private static MCIdentitySkillsProvider skills() {
           return Bukkit.getPluginManager().isPluginEnabled("MCIdentitySkills")
                   ? Bukkit.getServicesManager().load(MCIdentitySkillsProvider.class) : null;
       }
   }
   ```

2. The signature is `CompletableFuture<EquipResult> equipHeldSkill(UUID playerUuid, int slot)`. No permission is checked, so check your own first. The future may complete on a storage or server thread: go back to the player's scheduler before you use the server API.
3. `EquipResult` is in `io.github.mcoriax.mcidentityskills.api.model`:

| Value | Meaning |
|---|---|
| `EQUIPPED` | Done, one item was taken from the hand |
| `SLOT_OCCUPIED`, `DUPLICATE_SKILL` | The slot is filled, or the skill is in another slot |
| `INVALID_SLOT` | Not 1 to 10 |
| `NO_PROFESSION`, `BASE_PROFESSION` | The player wears none, or the base `player` profession |
| `WRONG_PROFESSION` | The item is for another profession; the player was told |
| `UNREADABLE_ITEM` | The hand holds no usable skill item, or one this server did not make |
| `ITEM_MOVED`, `BUSY` | The item left the hand, or an equip is running. Try again |
| `STORAGE_FAILED` | Nothing stored, the player keeps the item |
| `STORAGE_UNCLEAR` | Storage failed during the write. The item is not given back; the server log holds it |
| `PLAYER_OFFLINE` | The player is not online |

4. Only `EQUIPPED` is a success. Your code tells the player about the other results.

## Without MCIdentitySkills

`equipHeld` gives false.

## Verification

1. Hold a skill item of your profession and call `equipHeld(uuid, 1)`: true, and `/skill` shows it.
2. Call it again with another skill item and slot 1: false.
