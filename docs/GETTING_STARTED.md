# Getting started

Human Delight adds nutrition profiles for Farmer's Delight foods. Use datapacks to change nutrition values and selected foods' temperature or toxin effects.

## Install

Use Minecraft **1.21.1** with **Java 21** and either **Forge** or **NeoForge**. Install matching versions of:

- Human Nature **0.4.1 or newer**
- Farmer's Delight for Minecraft 1.21.1 and your chosen loader
- Human Delight for Minecraft 1.21.1 and the same loader

For multiplayer, install compatible copies of the required mods on the server and each client. Put datapacks on the server; a datapack installed only on a client cannot change server nutrition.

## Change a food's nutrition with a datapack

Create or edit a world datapack. In single-player, put it in the world's `datapacks` folder. On a dedicated server, put it in the active world folder. Use the food's item ID to choose the file path:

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

Enable the datapack and run `/reload`. When multiple packs define the same file, Minecraft uses the higher-priority pack. Tooltips show the active Human Delight profile. Human Nature may still skip gains if its settings disable the feature or the player is in creative or spectator mode.

See [built-in food values](FOOD_VALUES.md), the [datapack format guide](DATAPACKS.md), and the guide to [temperature and toxin effects](CONSUMPTION.md).
