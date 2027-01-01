---
name: mcidentityskills-read-equipped-skills
description: Lets another plugin read the equipped skills and item cooldowns of a player in MCIdentitySkills. Use it when you show a loadout or act on which skills a player has.
metadata:
  tags: agents/skill plugin/mcidentityskills
  updated: "2027-01-01"
---

# Read Equipped Skills

Each player has ten skill slots, 1 to 10; slot 10 is the ultimate. An equipped skill stays for good.

## When to Use

- A scoreboard, a profile page or a rule that depends on the skills of a player.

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

   import io.github.mcoriax.mcidentityskills.api.model.SkillData;
   import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;

   import org.bukkit.Bukkit;

   import java.util.Map;
   import java.util.Optional;
   import java.util.UUID;
   import java.util.concurrent.CompletableFuture;

   public final class Loadouts {

       /** @return slot number to skill; empty on a server without MCIdentitySkills */
       public CompletableFuture<Map<Integer, Optional<SkillData>>> equipped(UUID playerUuid) {
           MCIdentitySkillsProvider skills = skills();
           return skills == null ? CompletableFuture.completedFuture(Map.of())
                   : skills.getEquippedSkills(playerUuid);
       }

       /** @return milliseconds until the item of this skill code can be used again */
       public long cooldownMillis(UUID playerUuid, String skillCode) {
           MCIdentitySkillsProvider skills = skills();
           return skills == null ? 0L : skills.getSkillCooldownMillis(playerUuid, skillCode);
       }

       /** The API of MCIdentitySkills, or null on a server without it. */
       private static MCIdentitySkillsProvider skills() {
           return Bukkit.getPluginManager().isPluginEnabled("MCIdentitySkills")
                   ? Bukkit.getServicesManager().load(MCIdentitySkillsProvider.class) : null;
       }
   }
   ```

2. The signatures:

| Signature | Returns |
|---|---|
| `CompletableFuture<Map<Integer, Optional<SkillData>>> getEquippedSkills(UUID playerUuid)` | Online or offline player. A slot in the map is taken; empty value means its item cannot be read |
| `CompletableFuture<Map<Integer, String>> getEquippedItems(UUID playerUuid)` | The stored items as text; `StoredItems.decode(text, 1)[0]` of MCLibs gives the `ItemStack` |
| `long getSkillCooldownMillis(UUID playerUuid, String skillCode)` | The item's own cooldown left, from memory. MythicMobs cooldowns are not included |

3. `SkillData(String skillCode, String profession, String displayName, String skillSkin, int cooldownSeconds)`; `displayName` and `skillSkin` may be `null`.
4. A future fails when storage fails. Do not treat that as "no skills". It may complete on a storage or server thread: go back to the player's scheduler before you use the server API.

## Without MCIdentitySkills

`equipped` gives an empty map and `cooldownMillis` gives 0.

## Verification

1. Equip a skill with `/skill` and call `equipped`: the slot holds its code.
2. Call it for a new player: the map is empty.
