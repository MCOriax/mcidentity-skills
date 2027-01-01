---
name: mcidentityskills-add-custom-skill
description: Lets another plugin add its own identity skill from its jar, so that a skill item with its code runs the plugin code instead of MythicMobs. Use it when you write a skill in Java for MCIdentitySkills.
metadata:
  tags: agents/skill plugin/mcidentityskills
  updated: "2027-01-01"
---

# Add a Custom Skill

Your plugin registers a skill with an id. A skill item whose skill code equals the id runs your code. MythicMobs is not needed.

## When to Use

- You want a skill written in Java.

Not for a skill already made in MythicMobs: a skill item runs those by itself.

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

1. Add this class. Call `register` in `onEnable` and `unregister` in `onDisable`:

   ```java
   package com.example.yourplugin;

   import io.github.mcoriax.mcidentityskills.api.IdentitySkill;
   import io.github.mcoriax.mcidentityskills.api.model.SkillData;
   import io.github.mcoriax.mcidentityskills.common.MCIdentitySkillsProvider;

   import org.bukkit.Bukkit;
   import org.bukkit.entity.Player;

   import java.util.UUID;

   public final class DashSkill implements IdentitySkill {

       @Override
       public String id() {
           return "dash";
       }

       @Override
       public boolean cast(UUID casterUuid, SkillData skill) {
           Player player = Bukkit.getPlayer(casterUuid);
           if (player == null) {
               return false;
           }
           player.setVelocity(player.getLocation().getDirection().multiply(2));
           return true;
       }

       /** @return true when registered; false without the plugin or when the id is taken */
       public boolean register() {
           MCIdentitySkillsProvider skills = skills();
           return skills != null && skills.registerSkill(this);
       }

       public void unregister() {
           MCIdentitySkillsProvider skills = skills();
           if (skills != null) {
               skills.unregisterSkill(id());
           }
       }

       /** The API of MCIdentitySkills, or null on a server without it. */
       private static MCIdentitySkillsProvider skills() {
           return Bukkit.getPluginManager().isPluginEnabled("MCIdentitySkills")
                   ? Bukkit.getServicesManager().load(MCIdentitySkillsProvider.class) : null;
       }
   }
   ```

2. The signatures:

| Signature | Meaning |
|---|---|
| `String IdentitySkill.id()` | The skill code of the items. Letter case and outer spaces are ignored. Read once |
| `boolean IdentitySkill.cast(UUID casterUuid, SkillData skill)` | `true` starts the item cooldown; `false` tells the player the skill could not be cast |
| `boolean registerSkill(IdentitySkill skill)` | `false` when the id is taken; the first one stays. Throws `IllegalArgumentException` for a blank id |
| `boolean unregisterSkill(String id)` | `true` when removed |
| `boolean hasSkill(String id)` | `true` when a custom skill has the id |

3. `SkillData(String skillCode, String profession, String displayName, String skillSkin, int cooldownSeconds)` is what the used item defines. `displayName` and `skillSkin` may be `null`.
4. Before `cast` runs, the plugin has checked that the worn profession equals the item's profession and that the item's cooldown is over. Do not check again.
5. `cast` runs on the thread that owns the player, also on Folia. Do not block. For work elsewhere use your server's schedulers. Anything it throws is logged and counts as `false`.
6. An id equal to a MythicMobs skill takes its place for every item.
7. Make an item with `/skill give <player> dash <profession> [cooldown]`.

## Without MCIdentitySkills

`register` returns `false`. Keep these types in this class and create it only when `Bukkit.getPluginManager().isPluginEnabled("MCIdentitySkills")` is true, because it implements a type of the plugin.

## Verification

1. Start the server, run `/skill give <you> dash <your profession> 5`, hold the item and right-click: you dash.
2. Right-click again at once: the cooldown message appears.
3. Wear another profession: the item is refused.
