# Profession Restriction

The plugin's central rule:

> A player may equip or use a skill item only while the profession of their
> currently worn MCIdentityProfessions profession matches the `profession` stored in the
> item's persistent data container.

## Matching

Comparison is **case-insensitive** and ignores surrounding whitespace, because
profession system codes are authored by hand — in the MCIdentityProfessions settings
 and in the `/skill give` command — and the two spellings must still line
up.

It is otherwise **exact**. There is no wildcard, no `any`, no prefix match, and
no list of alternates: a skill item belongs to exactly one profession.

| Item profession | Active profession | Result |
|---|---|---|
| `miner` | `miner` | allowed |
| `Miner` | `  MINER ` | allowed |
| `miner` | `archer` | denied |
| `miner` | `mine` | denied |
| `*` | `miner` | denied |
| *(blank)* | `miner` | denied — malformed item |
| `miner` | *(no worn profession)* | denied |
| `miner` | `player` | denied — see below |
| `player` | `player` | denied — see below |

## The base `player` profession owns no skills

`player` is the reserved base profession every player starts
with. It is the one profession that never matches:

* A skill item cannot be equipped or used while the base profession is worn,
  **whatever profession the item asks for**.
* An item stamped with `player` does not change that. The base profession is
  answered before the comparison, so no item can be built that grants it a
  skill.
* `/skill` refuses to open the menu, and equipping refuses to write a slot.

Skills belong to a chosen profession, so a player picks one first:

```text
[Skill] Your base player profession has no skills. Wear another profession to use one.
```

## When the check runs

| Action | Trigger |
|---|---|
| Equip | Moving or dragging the item into a slot, or selecting the hotbar slot it sits in |
| Use | Right-clicking with the item in the main hand |
| Place | Always refused — see below |

The hotbar-selection case matters because an item can reach a player's hand
without ever passing through this plugin — dropped by a mob, moved by a hopper,
or simply still held after a profession swap.

## Skill items are never placeable

A skill item is built on a player head, which vanilla treats as a placeable
block. Placing one would strip the item into a block state and leave a head
anyone could break and pick up, so **every** attempt to place a skill item is
cancelled — regardless of profession, and even for a malformed item. Skill items
are equipment: they are held and right-clicked, never set down.

## Denials

Every denial names the profession the item requires, so a player can tell an item
they will never be able to use from one they only need to swap profession for:

```text
[Skill] This skill belongs to the miner profession, but you are playing as archer.
```

## Fail closed

Anything that stops the plugin from **proving** a player is allowed denies the
action:

* The item's data is missing or unreadable.
* The player has no worn profession cached.
* The active profession cannot be read from MCIdentityProfessions.
* The worn profession is the base `player` profession.

There is no permissive default and no way to switch the restriction off. A build
where skill items work regardless of profession is not a supported
configuration.
