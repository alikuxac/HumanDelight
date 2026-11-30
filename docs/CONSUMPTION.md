# Food and drink effects

Human Delight adds optional temperature and toxin effects for selected Farmer's Delight foods. These effects are separate from nutrition values and do not add items or recipes.

## Built-in effects

| Food | Human Delight effect |
| --- | --- |
| farmersdelight:melon_juice | Moves body temperature 0.25 toward 37 |
| farmersdelight:melon_popsicle | Moves body temperature 0.5 toward 37 |
| farmersdelight:milk_bottle | Reduces toxin buildup by 15 points |
| farmersdelight:hot_cocoa | Reduces toxin buildup by 10 points |

Temperature adjustments do not move temperature past 37. Toxin buildup cannot go below zero. These are gameplay tuning values, not real-world nutrition or health measurements. Farmer's Delight's own food effects remain in place. The matching Human Nature feature must be enabled for an effect to apply.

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

- temperature_change: number from -1 to 1. A negative value cools toward 37; a positive value warms toward 37. Default: 0.
- toxin_reduction: number from 0 to 100; reduces toxin buildup by that many points. Default: 0.
- cooldown_ticks: integer from 20 to 12000. Default: 200 ticks. The cooldown is shared across foods with Human Delight effects for each player.
- enabled: optional boolean. Set it to false to disable Human Delight's extra effect for that item.

The server's datapack controls multiplayer effects. Put the pack in the active world's datapacks folder and run /reload; normal datapack priority decides which file wins. To edit nutrition values instead, see the Nutrition datapack guide.
