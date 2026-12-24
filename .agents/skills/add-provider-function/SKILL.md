---
name: add-provider-function
description: Adds one public function to MCIdentitySkillsProvider, the API file of MCIdentitySkills, with its test and its user skill. Use when another plugin or a command needs something the provider does not offer yet.
metadata:
  tags: agents/skill area/api
  related: "skill-provider-contract"
  updated: "2026-12-24"
---

# Add a Provider Function

Outcome: one new function in the provider that other plugins and this plugin's commands, menu and tools can call.

## When to Use

- Another plugin needs data or an action of MCIdentitySkills.

Not for something only one internal class uses.

## Steps

Sources are under `src/main/java/io/github/mcoriax/mcidentityskills/` of each module.

1. Pick the class that does the work; the provider only calls it.

   | The function | The work goes in |
   |---|---|
   | reads or writes equipped slots | `api/db/IMCIdentitySkillDB` and every backend in `common/db` and `common/central` |
   | needs a player or an item | `common/SkillServer`, implemented in `bukkit/BukkitSkillServer` on the player's thread |
   | is a rule or in-memory state | a class in `common`, such as `SkillHandlers` or `SkillCooldowns` |

2. Add it to `common/.../MCIdentitySkillsProvider.java`: at most one guard, then one call. No loop, stream, cache, lock, log or scheduling. Example:
   ```java
   /**
    * Reports whether a custom skill is registered.
    *
    * @param id the id; letter case is ignored
    * @return true when it is
    */
   public boolean hasSkill(String id) {
       return handlers.has(id);
   }
   ```
3. Document it in that Javadoc only: what it does, parameters, what the future holds, failures, thread. Only JDK and `api` types; no server type.
4. Commands, menu, listeners and tools get the provider by constructor from `MCIdentitySkillsLifecycle`; replace what they called before.
5. Test the class that does the work in its module. `ProviderIsAnApiFileTest` fails when logic is in the provider.
6. In the same commit, add the exact signature to the matching `skills/mcidentityskills-*/SKILL.md`, or add a new one for a new job, and update `wiki/reference/api.md`. The website publishes `skills/`, so write only what a caller needs and compile each Java example.

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`. It needs `GITHUB_ACTOR` and `GITHUB_TOKEN`.
- Every public function of the provider is in a file under `skills/`.
