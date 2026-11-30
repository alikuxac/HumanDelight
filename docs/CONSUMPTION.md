# Food and drink effects

Human Delight adds temperature and toxin effects to selected Farmer's Delight foods. Use a datapack to change each item's effects.

## Built-in effects

| Food | Human Delight effect |
| --- | --- |
| farmersdelight:melon_juice | Cools body temperature by up to 0.25 toward 37 |
| farmersdelight:melon_popsicle | Cools body temperature by up to 0.5 toward 37 |
| farmersdelight:milk_bottle | Reduces toxin buildup by 15 points |
| farmersdelight:hot_cocoa | Reduces toxin buildup by 10 points |

Temperature moves toward 37 without crossing it, and toxin buildup stops at zero. These values tune gameplay; they are not nutrition or health measurements. Farmer's Delight's effects still apply. Human Nature's matching temperature or toxin feature must be enabled.

## Customize with a datapack

On the server, create a file at:

    data/<item namespace>/humandelight/consumption/<item path>.json

For example, to change the melon juice effect, create:

    data/farmersdelight/humandelight/consumption/melon_juice.json

The file can contain these fields:

    {
      "temperature_change": -0.25,
      "toxin_reduction": 0,
      "cooldown_ticks": 200
    }

- temperature_change: amount from -1 to 1. Negative values cool toward 37; positive values warm toward 37. Defaults to 0.
- toxin_reduction: amount from 0 to 100 removed from toxin buildup. Defaults to 0.
- cooldown_ticks: integer from 20 to 12000. Defaults to 200 ticks. The cooldown applies to all configured foods for each player.
- enabled: set it to false to disable Human Delight's effect for this item.

The server's datapack controls these effects in multiplayer. Put the pack in the active world's `datapacks` folder and run `/reload`. If packs define the same profile, the higher-priority file wins. To change nutrition values, see the [nutrition datapack guide](DATAPACKS.md).
