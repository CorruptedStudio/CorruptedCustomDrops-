# CorruptedCustomDrops

A powerful, data-driven Minecraft Paper plugin for managing custom drops from mobs and blocks.

## Features

- **Mob Drop System**: Configure custom drops for any mob type
- **Block Drop System**: Configure custom drops for any block type
- **Natural Drops Toggle**: Enable/disable vanilla drops per entity
- **Silk Touch Support**: Configurable silk touch behavior for blocks
- **Custom XP**: Set custom experience rewards
- **Multiple Drop Modes**: 
  - `DROP_ALL`: All configured drops are processed
  - `PER_ITEM_CHANCE`: Each item rolls independently
  - `RANDOM_PERCENTAGE`: One random item based on chance
- **GUI Editor**: Inventory-based configuration management
- **Command System**: Full command support with tab completion
- **Manual JSON Editing**: Server owners can manually create/edit config files

## Installation

1. Download the latest JAR file
2. Place it in your `plugins/` folder
3. Restart your server
4. Configuration files will be created in `plugins/CorruptedCustomDrops/`

## Commands

### Admin Commands (require `ccd.admin` permission)

```
/ccd gui                  - Open the GUI editor
/ccd reload               - Reload all configurations
/ccd add mob <entity>     - Create a new mob config
/ccd edit mob <entity>    - Edit an existing mob config
/ccd remove mob <entity>  - Delete a mob config
/ccd add block <material> - Create a new block config
/ccd edit block <material>- Edit an existing block config
/ccd remove block <material> - Delete a block config
/ccd help                 - Show help message
```

## Configuration

### Directory Structure

```
plugins/CorruptedCustomDrops/
├── config.yml           (Global settings)
├── mobs/                (Mob configurations)
│   ├── zombie.json
│   ├── skeleton.json
│   └── ...
└── blocks/              (Block configurations)
    ├── diamond_ore.json
    ├── iron_ore.json
    └── ...
```

### Global Configuration (config.yml)

```yaml
# XP Handling Mode: DROP_XP_ORBS or GIVE_XP_TO_PLAYER
xp-mode: DROP_XP_ORBS

# Global Silk Touch Default (per-block config can override)
silk-touch-default: false

# Debug logging
debug: false

# Storage paths
storage:
  mobs-folder: 'mobs'
  blocks-folder: 'blocks'
```

### Mob Configuration (JSON)

Example: `plugins/CorruptedCustomDrops/mobs/zombie.json`

```json
{
  "entity": "ZOMBIE",
  "natural-drops": false,
  "drop-mode": "PER_ITEM_CHANCE",
  "min-xp": 5,
  "max-xp": 6,
  "drops": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440001",
      "enabled": true,
      "chance": 12.5,
      "amount-mode": "RANGE",
      "min-amount": 1,
      "max-amount": 3,
      "command": "",
      "item": {
        "material": "BONE",
        "display-name": "Rotten Bone Fragment",
        "lore": ["A cursed bone fragment"]
      }
    },
    {
      "id": "550e8400-e29b-41d4-a716-446655440002",
      "enabled": true,
      "chance": 1.0,
      "amount-mode": "FIXED",
      "fixed-amount": 1,
      "command": "/give %player% emerald 1",
      "item": {
        "material": "GOLD_NUGGET",
        "display-name": "Cursed Coin",
        "lore": []
      }
    }
  ]
}
```

### Block Configuration (JSON)

Example: `plugins/CorruptedCustomDrops/blocks/diamond_ore.json`

```json
{
  "material": "DIAMOND_ORE",
  "natural-drops": false,
  "silk-touch": false,
  "drop-mode": "PER_ITEM_CHANCE",
  "min-xp": 3,
  "max-xp": 5,
  "drops": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440003",
      "enabled": true,
      "chance": 20.0,
      "amount-mode": "FIXED",
      "fixed-amount": 1,
      "command": "",
      "item": {
        "material": "AMETHYST_SHARD",
        "display-name": "Shattered Crystal",
        "lore": ["A rare crystal shard"]
      }
    },
    {
      "id": "550e8400-e29b-41d4-a716-446655440004",
      "enabled": true,
      "chance": 2.0,
      "amount-mode": "RANGE",
      "min-amount": 1,
      "max-amount": 2,
      "command": "",
      "item": {
        "material": "GLOWSTONE_DUST",
        "display-name": "Rare Gem Dust",
        "lore": []
      }
    }
  ]
}
```

## JSON File Format

### Mob Configuration Fields

- **entity** (string): Bukkit EntityType name (e.g., "ZOMBIE", "SKELETON")
- **natural-drops** (boolean): Enable vanilla drops (default: true)
- **drop-mode** (string): DROP_ALL, PER_ITEM_CHANCE, or RANDOM_PERCENTAGE
- **min-xp** (integer): Minimum XP to award (default: 0)
- **max-xp** (integer): Maximum XP to award (default: 0)
- **drops** (array): List of custom drop entries

### Block Configuration Fields

- **material** (string): Bukkit Material name (e.g., "DIAMOND_ORE", "IRON_ORE")
- **natural-drops** (boolean): Enable vanilla drops (default: true)
- **silk-touch** (boolean): Enable silk touch behavior (default: false)
- **drop-mode** (string): DROP_ALL, PER_ITEM_CHANCE, or RANDOM_PERCENTAGE
- **min-xp** (integer): Minimum XP to award (default: 0)
- **max-xp** (integer): Maximum XP to award (default: 0)
- **drops** (array): List of custom drop entries

### Custom Drop Fields

- **id** (string): UUID for drop identity (used to prevent item spoofing)
- **enabled** (boolean): Enable/disable this drop
- **chance** (number): Percentage chance (0-100)
- **amount-mode** (string): FIXED or RANGE
- **fixed-amount** (integer): Amount if FIXED mode
- **min-amount** (integer): Minimum amount if RANGE mode
- **max-amount** (integer): Maximum amount if RANGE mode
- **command** (string): Optional command to execute when dropped (use %player% for player name)
- **item** (object): Exact item data (material, display name, lore, etc.)

## Drop Modes Explained

### DROP_ALL
All enabled drops are processed. Each drop that passes its chance check will be added to the drops.

**Example:**
- Item A: 50% chance
- Item B: 30% chance
- Result: Could drop A, B, both, or neither

### PER_ITEM_CHANCE
Each drop rolls independently. The result is based on individual chances.

**Example:**
- Item A: 20% chance
- Item B: 20% chance
- Result: Likely to drop 0-2 items

### RANDOM_PERCENTAGE
One item is selected based on total chance pool. Only one item maximum will drop.

**Example:**
- Item A: 60% (60% chance to be selected)
- Item B: 40% (40% chance to be selected)
- Result: Either A, B, or nothing

## Manual File Creation

1. Create a `.json` file in `plugins/CorruptedCustomDrops/mobs/` or `plugins/CorruptedCustomDrops/blocks/`
2. Use the examples above as templates
3. Ensure valid JSON syntax
4. Run `/ccd reload` to load the configuration

Invalid files will be logged but will not crash the plugin.

## Error Handling

- **Invalid JSON**: File will be skipped with a warning logged
- **Invalid EntityType**: Configuration will be skipped with a warning
- **Invalid Material**: Configuration will be skipped with a warning
- **Malformed Drop**: Drop entry will be skipped, others in the config will load
- **File I/O Error**: Error will be logged, other files will continue loading

## Permissions

- `ccd.admin` - Access all commands (default: OP)
- `ccd.gui` - Use the GUI editor (default: OP)
- `ccd.reload` - Reload configurations (default: OP)

## Troubleshooting

### Drops not appearing
- Check if the configuration file is valid JSON
- Verify the entity type or material name is correct
- Check the server console for errors
- Ensure natural-drops is set to false if you only want custom drops

### Custom items not preserving data
- Ensure the item serialization includes all necessary NBT data
- Check that the item data is valid Bukkit ItemStack format

### Commands not working
- Verify you have the `ccd.admin` permission
- Check that the plugin is loaded (`/plugins` command)
- Try `/ccd help` for command syntax

## Building from Source

```bash
# Build the JAR file
./gradlew buildJar

# JAR will be in: build/libs/CorruptedCustomDrops-1.0.0-all.jar
```

## Support & Issues

For issues or feature requests, visit the GitHub repository.

## License

All rights reserved.
