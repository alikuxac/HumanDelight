# Nutrition datapacks

Minecraft 1.21.1 uses pack format 48. Put a pack folder under `<world>/datapacks/` with `pack.mcmeta` at its root:

```json
{
  "pack": {
    "pack_format": 48,
    "description": "Custom Human Delight food values"
  }
}
```

## Override the bundled presets

You can replace any built-in profile without modifying the mod JAR. In single player, install the datapack in that world's `datapacks` folder. On a multiplayer server, the administrator installs it in the server world's `datapacks` folder; the server's values apply to every player.

For a ready-to-edit pack:

1. Copy `examples/datapacks/humandelight-example` into `<world>/datapacks/`, keeping `pack.mcmeta` directly inside the copied folder.
2. Edit `humandelight-example/data/farmersdelight/humandelight/nutrition/cooked_rice.json`, or add matching paths for other items.
3. Run `/reload`. If the pack is disabled or another pack takes priority, run `/datapack enable "file/humandelight-example" last`, then `/reload`.

These commands require cheats or server operator permission. A local client resource pack cannot override server nutrition. After a successful reload, the server sends the new profile values to connected clients for their tooltips.

## File location

Use `data/<item namespace>/humandelight/nutrition/<item path>.json`.

| Consumed item | Profile file |
| --- | --- |
| `farmersdelight:cooked_rice` | `data/farmersdelight/humandelight/nutrition/cooked_rice.json` |
| `minecraft:apple` | `data/minecraft/humandelight/nutrition/apple.json` |
| `anothermod:food/soup` | `data/anothermod/humandelight/nutrition/food/soup.json` |

The item ID comes from the resource path. There is no `item` field. Any registered item can have a profile, but a gain is only applied when Human Nature emits its consumption event for that item. An item not present in the registry is skipped with a warning.

## Values

```json
{
  "calcium": 0,
  "carbohydrates": 30,
  "vitamins": 5
}
```

Each field is required and must be an integer in `0..100`. This is the gain for one completed consumption, regardless of the inventory stack count. The entire tuple replaces Human Nature's default tag gains. Explicit zero is meaningful:

```json
{
  "calcium": 0,
  "carbohydrates": 0,
  "vitamins": 0
}
```

To stop overriding an item and let Human Nature calculate its tag gains, replace its file with:

```json
{
  "enabled": false
}
```

`enabled` defaults to true. Unknown fields are errors. With `enabled: false`, gains are ignored and may be omitted.

## Reload and priority

Run `/reload` after changing packs. Ordinary resource pack priority determines the winning file at each exact path. JSON fields are not merged with lower packs. To override a built-in preset, use its namespace and path; placing a second file under your own namespace targets a different item.

Each reload publishes a fresh map. Removing an override reveals a lower priority preset if one exists, otherwise it restores tag fallback. A disabled profile removes the winning override. Invalid winning profiles are logged and omitted, resulting in tag fallback rather than resurrection of the lower priority preset.

The server sends the complete map on login and successful reload. Clients do not need matching datapacks and cannot change the gains with local resource files. Profile tooltips disappear when a profile is disabled, invalid or absent; Human Nature's tag gains may still apply.

At most 4096 active profiles can be synchronized, with item IDs up to 128 characters. A map exceeding these limits rejects the reload rather than sending a truncated table. The previous map remains until a valid replacement is loaded. No per-tick inventory scan is used.

Only item-consumption events are handled. Taking a serving from a feast into an item is supported when that item is eaten; direct eating of placed blocks is outside this integration. Item components and custom recipes do not change the tuple: profiles match item ID only.
