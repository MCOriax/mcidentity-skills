---
name: mcidentityskills-create-skill-item
description: Lets another plugin create a skill item of MCIdentitySkills and give it to a player. Use it when a quest, shop or reward hands out skills.
metadata:
  tags: agents/skill plugin/mcidentityskills
  updated: "2027-01-01"
---

# Create a Skill Item

A skill item is a player head that carries a skill code and one profession. Right-clicking it casts the skill.

## When to Use

- A reward, a shop or a kit gives a skill.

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
    compileOnly 'io.github.mcoriax:mcidentity-skills-api:0.20.0'
    compileOnly 'io.github.mcoriax:mcidentity-skills-common:0.20.0'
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

   import java.util.UUID;
   import java.util.concurrent.CompletableFuture;

   public final class SkillRewards {

       /** @return a future with true when the player got the item */
       public CompletableFuture<Boolean> give(UUID playerUuid, String skillCode, String profession) {
           MCIdentitySkillsProvider skills = skills();
           return skills == null ? CompletableFuture.completedFuture(false)
                   : skills.giveSkillItem(playerUuid, new SkillData(skillCode, profession, "Dash", null, 5));
       }

       /** The API of MCIdentitySkills, or null on a server without it. */
       private static MCIdentitySkillsProvider skills() {
           return Bukkit.getPluginManager().isPluginEnabled("MCIdentitySkills")
                   ? Bukkit.getServicesManager().load(MCIdentitySkillsProvider.class) : null;
       }
   }
   ```

2. The signature is `CompletableFuture<Boolean> giveSkillItem(UUID playerUuid, SkillData skill)`. `false` means the player is offline or the item could not be written. What does not fit in the inventory drops at their feet. This is the only way to make a skill item: it writes a seal, and an item without one is refused. No permission is checked.
3. `SkillData(String skillCode, String profession, String displayName, String skillSkin, int cooldownSeconds)`:
   - `skillCode`: a MythicMobs skill or a custom skill id. Required.
   - `profession`: the MCIdentityProfessions profession code that may use it. Required.
   - `displayName`, `skillSkin`: may be `null`.
   - `cooldownSeconds`: 0 to 86400; 0 adds no cooldown.

   The constructor throws `IllegalArgumentException` when a required value is blank or longer than 128 characters. `SkillData.of(skillCode, profession)` sets only the required values.
4. The future may complete on a server or caller thread. Go back to the player's scheduler before you use the server API.

## Without MCIdentitySkills

`give` gives false.

## Verification

1. Call `give` for an online player: the head appears. `/skill info` shows its code and profession.
2. Call it for an offline player: false.
