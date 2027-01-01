---
name: mcidentityskills-listen-skill-events
description: Lets another plugin watch or cancel the equip and use events of MCIdentitySkills. Use it to add your own rule, such as no skills in a safe zone.
metadata:
  tags: agents/skill plugin/mcidentityskills
  updated: "2027-01-01"
---

# Listen to Skill Events

Both events fire after the profession check passed. Cancelling one adds a rule of your own.

## When to Use

- You block, count or log skill use.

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
    compileOnly 'io.github.mcoriax:mcidentity-skills-bukkit:0.20.0'
}
```

- Never shade these libraries. The server already runs them.

## Steps

1. Add this listener and register it only when MCIdentitySkills is enabled:

   ```java
   package com.example.yourplugin;

   import io.github.mcoriax.mcidentityskills.bukkit.event.MCIdentitySkillUseEvent;

   import org.bukkit.event.EventHandler;
   import org.bukkit.event.Listener;

   public final class SafeZone implements Listener {

       @EventHandler(ignoreCancelled = true)
       public void onUse(MCIdentitySkillUseEvent event) {
           if (event.getPlayer().getWorld().getName().equals("spawn")) {
               event.setCancelled(true);
               event.setCancelReason("No skills at spawn.");
           }
       }
   }
   ```

2. In `onEnable`:
   ```java
   if (getServer().getPluginManager().isPluginEnabled("MCIdentitySkills")) {
       getServer().getPluginManager().registerEvents(new SafeZone(), this);
   }
   ```
3. The events, in `io.github.mcoriax.mcidentityskills.bukkit.event`:

| Event | Fires when |
|---|---|
| `MCIdentitySkillUseEvent` | A player right-clicks an allowed skill item whose cooldown is over, before the skill runs (MythicMobs or custom) |
| `MCIdentitySkillEquipEvent` | A player moves or selects an allowed skill item into a hand or equipment slot. It does not fire when a skill goes into a skill slot |

4. Both have `Player getPlayer()`, `ItemStack getItem()`, `SkillData getSkill()`, `setCancelled(boolean)` and `setCancelReason(String)`; the player is told the reason. `SkillData` has `skillCode()`, `profession()`, `displayName()`, `skillSkin()` and `cooldownSeconds()`.
5. They fire on the thread that owns the player.

## Without MCIdentitySkills

The listener is never registered, so your plugin loads without it.

## Verification

1. Use a skill item at spawn: your message appears and nothing is cast.
2. Use it elsewhere: it casts.
