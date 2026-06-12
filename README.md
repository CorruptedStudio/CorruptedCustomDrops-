# CorruptedCustomDrops

CorruptedCustomDrops (CCD) is a data-driven plugin that lets you replace or add to a mob's or block's normal drops with **exact item stacks** (including enchantments, custom names, NBT, etc.), with configurable drop chances, amounts, XP behavior, and commands to run on drop.

Everything is stored as JSON files on disk, one file per mob type and one file per block type, so configs can be hand-edited, copied between servers, or generated through the in-game GUI.

---

## 1. Installation

1. Drop the plugin jar into your `plugins/` folder and start the server once.
2. This creates the data folder: `plugins/CorruptedCustomDrops/`
   - `config.yml`
   - `mobs/` – one JSON file per configured mob (e.g. `zombie.json`)
   - `blocks/` – one JSON file per configured block (e.g. `diamond_ore.json`)
   - `README.md` (a copy of this file)

---

## 2. Permissions & Commands

Everything is gated behind a single permission:

| Permission | Default | Description |
|---|---|---|
| `corruptedcustomdrops.admin` | `op` | Access to all `/ccd` commands and the GUI |

Commands (root command `/ccd`):

| Command | Description |
|---|---|
| `/ccd gui` | Opens the main GUI (players only) |
| `/ccd reload` | Reloads all mob/block JSON files from disk |
| `/ccd add mob <entity>` | Creates a new mob config (e.g. `zombie`, `enderman`) |
| `/ccd edit mob <entity>` | Opens the GUI editor for that mob (creates it if it doesn't exist) |
| `/ccd remove mob <entity>` | Deletes the mob config and its JSON file |
| `/ccd add block <material>` | Creates a new block config (e.g. `diamond_ore`, `coal_ore`) |
| `/ccd edit block <material>` | Opens the GUI editor for that block (creates it if it doesn't exist) |
| `/ccd remove block <material>` | Deletes the block config and its JSON file |

Tab-completion suggests valid living-entity names for mobs and valid block material names for blocks, and only suggests existing configs for `edit`/`remove`.

---

## 3. config.yml

```yaml
xp-mode: DROP_XP_ORBS
log-invalid-files: true
debug: false
```

| Key | Values | Description |
|---|---|---|
| `xp-mode` | `DROP_XP_ORBS` or `GIVE_XP_TO_PLAYER` | When a config has custom XP set, this controls whether the rolled XP is spawned as orbs at the death/break location, or given straight to the killer/breaker as experience. |
| `log-invalid-files` | `true`/`false` | If `true`, the console will warn about any JSON file in `mobs/` or `blocks/` that fails to load (bad entity/material, malformed JSON, etc.). |
| `debug` | `true`/`false` | If `true`, logs extra info when XP is delivered. |

---

## 4. Using the in-game GUI

Open the main menu with `/ccd gui`:

- **Mob Configs** – opens a selector; place/click a **spawn egg** from your inventory to create or edit that mob's config.
- **Block Configs** – opens a selector; click a **block item** from your inventory to create or edit that block's config.
- **Reload** – reloads all configs from disk (same as `/ccd reload`).
- **Save** – writes all currently loaded configs back to disk.

### The config editor (per mob or block)

- **Natural Drops** – toggle whether vanilla drops still happen alongside (or instead of) your custom drops.
- **Natural XP** – toggle whether vanilla XP still happens. If turned off and no custom XP range is set, no XP is given at all.
- **Silk Touch** (blocks only) – if ON, breaking the block with a Silk Touch tool skips all custom drop/XP logic entirely.
- **XP** – click and type in chat: `off` (vanilla/no custom XP), a single number like `5` (fixed XP), or a range like `5-8` (random XP between 5 and 8 inclusive).
- **Mode** – click to cycle the drop mode (see [Drop Modes](#5-drop-modes) below).
- **Drops** – opens the drop list for this mob/block.
- **Save** – writes this config to its JSON file immediately.
- **Back** – returns to the main menu.

### The drop list

- Each configured drop is shown as its actual item icon.
- **Left-click** an existing drop to edit it.
- **Right-click** an existing drop to delete it (auto-saves).
- **Add Drop** – click any item in your own inventory while this screen is open to add it as a new drop, using the *exact* item (including enchantments, name, lore, NBT). The amount in your inventory doesn't matter — only the item type/data is stored, with amount handled separately.
- **Back** – returns to the config editor.

### The drop editor (per item)

- **Chance** – click and type a number `0`–`100` (percent).
- **Amount Mode** – click to toggle between `FIXED` and `RANGE`.
- **Amount** – click and type either a single number (e.g. `1`) for fixed mode, or a range (e.g. `1-4`) for range mode. Typing a range automatically switches the mode to `RANGE`, and a single number switches it to `FIXED`.
- **Command** – click and type a console command to run whenever this drop is given, or type `off` to remove it. See [Command placeholders](#7-command-placeholders).
- **Enabled** – toggle whether this drop is considered at all.
- **Save** – saves this config and returns to the drop list.

---

## 5. Drop Modes

Set on the mob/block editor's **Mode** button, cycling through:

| Mode | Behavior |
|---|---|
| `DROP_ALL` | Every enabled drop with a valid item is given, ignoring its chance. |
| `PER_ITEM_CHANCE` | Each enabled drop independently rolls its own `chancePercent`. Any number of drops can result (including zero or all of them). |
| `RANDOM_PERCENTAGE` | Goes through the enabled drops in order and stops at the **first one** whose chance roll succeeds — so at most **one** drop is given. |

---

## 6. Adding Drops by Creating a File Yourself

Configs live at:

```
plugins/CorruptedCustomDrops/mobs/<entitytype>.json
plugins/CorruptedCustomDrops/blocks/<material>.json
```

The file name (lowercase) must match the Bukkit `EntityType` or `Material` enum name, e.g. `zombie.json`, `wither_skeleton.json`, `diamond_ore.json`, `deepslate_coal_ore.json`.

After creating or editing a file, run `/ccd reload` (or use the **Reload** button in the GUI) to load it.

### Shared fields (mobs and blocks)

| Field | Type | Notes |
|---|---|---|
| `naturalDrops` | boolean | `true` = vanilla drops also happen |
| `naturalXp` | boolean | `true` = vanilla XP also happens |
| `xpMin` / `xpMax` | integer or omit/`null` | Custom XP range. Omit both (or set to `null`) for "vanilla XP only" behavior |
| `dropMode` | `"DROP_ALL"`, `"PER_ITEM_CHANCE"`, or `"RANDOM_PERCENTAGE"` | See [Drop Modes](#5-drop-modes) |
| `drops` | array of drop objects | See below |

### Mob-only field

| Field | Type | Notes |
|---|---|---|
| `entityType` | string | A valid living `EntityType` enum name, e.g. `"ZOMBIE"`, `"ENDERMAN"`, `"WITHER_SKELETON"` |

### Block-only fields

| Field | Type | Notes |
|---|---|---|
| `material` | string | A valid block `Material` enum name, e.g. `"DIAMOND_ORE"`, `"COAL_ORE"` |
| `silkTouch` | boolean | If `true`, Silk Touch tools bypass all custom drop/XP logic for this block |

### Drop object fields

| Field | Type | Notes |
|---|---|---|
| `id` | string | Auto-generated UUID if missing — you can omit this when hand-writing a new entry |
| `enabled` | boolean | Whether this drop is considered |
| `serializedItem` | string | **Required for the drop to actually give an item** — a Base64-encoded Bukkit `ItemStack` (see note below) |
| `chancePercent` | number | `0`–`100` |
| `amountMode` | `"FIXED"` or `"RANGE"` | |
| `fixedAmount` | integer | Used when `amountMode` is `FIXED` (minimum 1) |
| `minAmount` / `maxAmount` | integer | Used when `amountMode` is `RANGE` (minimum 1, max ≥ min) |
| `command` | string or omit/`null` | Console command run when this drop is given |

> **Important — `serializedItem`:**
> This field is a Base64-encoded dump of a real `ItemStack` written via Bukkit's object serialization (`BukkitObjectOutputStream`). It's how the plugin preserves enchantments, custom names, lore, banners, written books, etc. exactly. There is **no human-friendly text format** for this — it's not a simple material name. In practice the easiest way to set it is:
>
> 1. In-game, run `/ccd edit mob <entity>` (or `block <material>`).
> 2. Open **Drops** → **Add Drop**, and click the item you want from your own inventory.
> 3. The plugin writes the correct `serializedItem` string into the JSON file for you.
>
> If you're hand-editing files, it's perfectly fine (and often easiest) to **add/adjust everything else manually** (`chancePercent`, `amountMode`, `command`, `enabled`, drop mode, XP, etc.) and only use the GUI step above to populate `serializedItem` for brand-new items. A drop with a missing/blank `serializedItem` is simply skipped when rolling drops, so it won't cause errors — it just won't drop anything until an item is set.

### Example: `mobs/zombie.json`

```json
{
  "naturalDrops": true,
  "naturalXp": false,
  "xpMin": 5,
  "xpMax": 8,
  "dropMode": "PER_ITEM_CHANCE",
  "entityType": "ZOMBIE",
  "drops": [
    {
      "enabled": true,
      "serializedItem": "<base64 string generated via the GUI>",
      "chancePercent": 25.0,
      "amountMode": "RANGE",
      "minAmount": 1,
      "maxAmount": 2,
      "command": "give %player% rotten_flesh 1"
    }
  ]
}
```

### Example: `blocks/diamond_ore.json`

```json
{
  "naturalDrops": false,
  "naturalXp": true,
  "dropMode": "RANDOM_PERCENTAGE",
  "material": "DIAMOND_ORE",
  "silkTouch": true,
  "drops": [
    {
      "enabled": true,
      "serializedItem": "<base64 string generated via the GUI>",
      "chancePercent": 100.0,
      "amountMode": "FIXED",
      "fixedAmount": 1
    },
    {
      "enabled": true,
      "serializedItem": "<base64 string generated via the GUI>",
      "chancePercent": 10.0,
      "amountMode": "FIXED",
      "fixedAmount": 1,
      "command": "broadcast %player% found a rare gem near %x%, %y%, %z%!"
    }
  ]
}
```

In this `diamond_ore` example, since `silkTouch` is `true`, mining with Silk Touch ignores all of this and the vanilla ore drops normally. Mining without Silk Touch suppresses the vanilla drop (`naturalDrops: false`), keeps vanilla XP (`naturalXp: true`), and uses `RANDOM_PERCENTAGE` mode so at most one of the two listed drops is given (the first one is guaranteed since its chance is 100%, unless it's been disabled or rolled out).

---

## 7. Command Placeholders

When a drop has a `command` set, it's executed by the console (so it can use any permission level). The leading `/` is optional. The following placeholders are replaced:

| Placeholder | Replaced with |
|---|---|
| `%player%` | Name of the killer (mobs) or the player who broke the block (blocks); empty if unknown |
| `%world%` | Name of the world the drop occurred in |
| `%x%` / `%y%` / `%z%` | Block coordinates of the drop location |

Example: `give %player% diamond 1` or `broadcast %player% triggered a drop at %x%, %y%, %z%!`

---

## 8. How Drops Are Triggered

- **Blocks**: on `BlockBreakEvent`. If Silk Touch is configured and the breaking tool has Silk Touch, the config is skipped entirely. Otherwise, vanilla drops/XP are suppressed as configured, custom XP is rolled and delivered, and custom drops are processed.
- **Mobs**: on `EntityDeathEvent`. Vanilla drops/XP are suppressed as configured, custom XP is rolled and delivered, and custom drops are processed.
- Items are spawned naturally at the death/break location (offset to the block center for blocks), with their amount capped at the item's max stack size.
- If a drop's `serializedItem` fails to deserialize (corrupted data), it's skipped and a warning is logged — it won't crash anything.

---

## 9. Quick Workflow Summary

1. `/ccd gui` → **Mob Configs** or **Block Configs** → select the target.
2. Toggle natural drops/XP, set a custom XP range or mode if desired.
3. Open **Drops** → **Add Drop**, click the exact item you want from your inventory.
4. Set its chance, amount, command, and enabled state.
5. **Save**. The config is now live (and written to its JSON file).
6. To tweak settings later without the GUI, edit the JSON file directly and run `/ccd reload`.
