# Getting started

Human Delight adds food profiles for Farmer's Delight foods. It does not add items or recipes.

## Install

Use Minecraft **1.21.1** with **Java 21** and either **Forge** or **NeoForge**. Install matching versions of:

- Human Nature **0.4.1 or newer**
- Farmer's Delight for Minecraft 1.21.1 and your chosen loader
- Human Delight for Minecraft 1.21.1 and the same loader

For multiplayer, the server and each player must use compatible copies of the required mods. Install the server's datapacks on the server; a datapack installed only on a client does not change server nutrition.

## Change a food's nutrition with a datapack

Create or edit a world datapack. In single player, put it in the world's `datapacks` folder. On a dedicated server, put it in the active world's `datapacks` folder. The datapack file path follows the food's item ID:

```text
data/<item namespace>/humandelight/nutrition/<item path>.json
```

For example, to replace the cooked rice profile, create:

```text
data/farmersdelight/humandelight/nutrition/cooked_rice.json
```

Use all three integer fields. These values replace the default Human Delight profile and the matching Human Nature tag gains for that food; they are not added on top:

```json
{
  "calcium": 0,
  "carbohydrates": 30,
  "vitamins": 5
}
```

Zero is a valid value. Setting all three to zero suppresses nutrition gains from the matching tags. To turn off a Human Delight override and return to Human Nature's normal tag behavior, use:

```json
{
  "enabled": false
}
```

Enable the datapack, then run `/reload`. If more than one datapack defines the same file, Minecraft's higher-priority pack wins. The item's tooltip shows the resolved Human Delight profile; actual gains can still be skipped by Human Nature configuration or for creative and spectator players.

See [all built-in food values](FOOD_VALUES.md) and the [datapack format guide](DATAPACKS.md) for more examples.
For temperature and toxin effects, see [Food and drink effects](CONSUMPTION.md).
