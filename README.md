# Human Delight

[![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-brightgreen.svg?style=flat-square)](https://minecraft.net/)
[![NeoForge 21.1.77+](https://img.shields.io/badge/NeoForge-21.1.77+-orange.svg?style=flat-square)](https://neoforged.net/)
[![Forge 52.1.20+](https://img.shields.io/badge/Forge-52.1.20+-blue.svg?style=flat-square)](https://files.minecraftforge.net/)
[![Human Nature API 0.4.1+](https://img.shields.io/badge/Human%20Nature%20API-0.4.1%2B-6b8e23.svg?style=flat-square)](https://jitpack.io/#alikuxac/HumanNature)
[![License: LGPL v3](https://img.shields.io/badge/License-LGPLv3-blue.svg?style=flat-square)](https://www.gnu.org/licenses/lgpl-3.0.html)

**Human Delight** connects Farmer's Delight foods to Human Nature's nutrition system in Minecraft **1.21.1**. It supports **NeoForge 21.1.77+** and **Minecraft Forge 52.1.20+**.

## Gameplay

- Supported foods provide configured calcium, carbohydrates, and vitamin gains per serving.
- Human Delight uses Human Nature's consumption hook to replace those three values before the core applies them. Human Nature continues to handle reserve limits, configuration checks, client reserve sync, and advancements.
- Foods without a Human Delight profile keep Human Nature's normal tag behavior.
- Human Delight adds no items, recipes, or nutrient types.

The configured values are gameplay tuning values, not real-world nutrient measurements.

---

## Food Profiles & Datapacks

Built-in profiles are stored in `common/src/main/resources/data/farmersdelight/humandelight/nutrition/`. You can override them with a world datapack without editing the mod JAR.

In single player, put the datapack in your world's `datapacks` folder. On a multiplayer server, the server administrator installs it and its values apply to everyone. A client-only datapack cannot change server nutrition. If multiple packs define the same file, the higher-priority pack wins.

For example, to replace cooked rice's profile, add `data/farmersdelight/humandelight/nutrition/cooked_rice.json` to your datapack:

```json
{
  "calcium": 0,
  "carbohydrates": 30,
  "vitamins": 5
}
```

These values replace the matching Human Nature tag gains; they are not added to them. All-zero values suppress those gains. Use `{"enabled": false}` to remove the Human Delight override and restore Human Nature's normal tag behavior. Reload the world to apply changes.

The tooltip shows the resolved Human Delight profile. Human Nature may still skip gains when physiology or nutrient reserves are disabled, or for creative and spectator players. Tooltips do not show tag fallback values for unlisted or disabled profiles, and do not account for overrides applied later by another addon.

---

## Documentation

- [Getting Started](docs/GETTING_STARTED.md) - installation and your first datapack override.
- [Datapack Format](docs/DATAPACKS.md) - file format and profile fields.
- [Food Values](docs/FOOD_VALUES.md) - built-in profiles and their values.
- [Example Datapack](examples/datapacks/humandelight-example) - a small pack to copy and customize.
- [Food and drink effects](docs/CONSUMPTION.md) - built-in temperature and toxin effects and how to customize them.

Project documentation is published at [docs.alikuxac.xyz](https://docs.alikuxac.xyz).

---

## Build & Installation

### Requirements

- **Java**: 21
- **Minecraft**: 1.21.1
- **NeoForge**: 21.1.77+
- **Minecraft Forge**: 52.1.20+
- **Human Nature**: 0.4.1 or newer; JitPack tag `v0.4.1-1.21.1`
- **Farmer's Delight**: a compatible Minecraft 1.21.1 release for the selected loader

Both Human Nature and Farmer's Delight are required at runtime on the server and client. Human Nature's API is a compile-only JitPack dependency; it does not install the full mod. Farmer's Delight is referenced by item IDs rather than Java classes. The metadata's Farmer's Delight `[1.2.0,)` range is a minimum, not a claim that every version and loader combination has been tested.

For installation steps, see the [Getting Started guide](docs/GETTING_STARTED.md).

### Building from Source

Build both loader versions with the Gradle wrapper:

```bash
./gradlew clean build
```

For local development, also place compatible full Human Nature and Farmer's Delight JARs in the selected loader's `run/mods` folder.

---

## License

Human Delight is licensed under the [GNU Lesser General Public License v3.0](LICENSE), matching the sibling Human Nature project. The Gradle wrapper is copied unchanged from that project. The distributed JARs include the GPL-3.0 license text for the linked Human Nature API.
