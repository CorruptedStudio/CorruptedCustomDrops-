# CorruptedCustomDrops

CorruptedCustomDrops is a Paper plugin for Minecraft 1.21.8+ that stores exact Bukkit `ItemStack` data and uses it for data-driven mob and block drops.

Natural drops and natural XP are controlled separately. If natural XP is OFF and an XP range is configured, CCD replaces vanilla XP with that configured amount.

## Commands

```text
/ccd add mob <entity>
/ccd edit mob <entity>
/ccd remove mob <entity>
/ccd add block <block>
/ccd edit block <block>
/ccd remove block <block>
/ccd gui
/ccd reload
```

## Storage

Files are stored in:

```text
plugins/CorruptedCustomDrops/
|-- mobs/
|   |-- zombie.json
|-- blocks/
|   |-- diamond_ore.json
|-- config.yml
```

Invalid JSON files are logged and skipped so the server can continue running.

## Notes

Items are stored with Bukkit object serialization encoded as Base64. Do not edit the serialized item value by hand unless you know what produced it.
