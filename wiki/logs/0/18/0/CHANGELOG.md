# Changelog: 0.18.0

**Released:** 2026-12-26

The key of the skill items is kept in the settings, so the plugin writes no file any more.

## Changed

- **Key of the skill items:** without a key of your own, the plugin makes one on the first start and saves it in the database of MCLibs, encrypted. Servers that share that database have the same key without any setup.
- MCLibs 0.10.0 or newer is required.

## Removed

- The file `plugins/MCIdentitySkills/item.key`.

## Upgrading

1. Before the first start, open the old `item.key` and copy its text.
2. Type `/mclibs settings secret MCIdentitySkills skill_items.key`, then type the key when it asks. Restart.
3. Without this step a new key is made, and older skill items stop working.
4. Delete the old file.
