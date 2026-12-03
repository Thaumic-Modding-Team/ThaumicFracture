# Copied Ores
## Description
Thaumic Fracture features a semi-dynamic ore system, that includes numerous custom "void ore" blocks that copy material properties from the ores in other mods.

The `copied_ores.json` configuration file is used to create, remove, or modify the numerous void ore blocks found within The Ways Between dimension.

While this configuration file is mostly intended for internal use, it can be modified by users to easily create new blocks that replicate the properties of existing blocks from other mods.

---

## Example
```json
[
  {
    "type": "aluminum",
    "modIds": [
      "embers",
      "galacticraftcore",
      "immersiveengineering",
      "tconstruct",
      "thermalfoundation"
    ],
    "copiedMaterials": [
      {"block": "embers:ore_aluminum", "meta": 0},
      {"block": "galacticraftcore:basic_block_core", "meta": 7},
      {"block": "immersiveengineering:ore", "meta": 1},
      {"block": "tconstruct:common_ore", "meta": 2},
      {"block": "thermalfoundation:ore", "meta": 4}
    ],
    "oreDicts": [
      "oreAluminum"
    ]
  }
]
```

---

## Settings
### `type`
The block type. This value determines the block registry name, so all entries must be unique. The block registry name will always be `void_ore_<type>`.

### `modIds`
A list of modIds required for this block to register. Only one mod from this list must be loaded for the list to create a material copy.

### `copiedMaterials`
A list of blocks that will that Thaumic Fracture will attempt to duplicate the block settings from. These settings include block hardness, explosion resistance, harvest level, and even drops in the case of blocks that drop other items, such as diamonds or coal.

This list is processed by first-found, meaning the first valid block in this list discovered by Thaumic Fracture will determine all material properties and drops. If certain drops or block properties are desired, the entry should be moved to the top of the list.

```json
{
  "block": "embers:ore_aluminum", 
  "meta": 0
}
```
- `block` - The block registry id.
- `meta` - The blockstate metadata.

### `oreDicts`
A list of ore dictionary entires that will be registered for this block.
