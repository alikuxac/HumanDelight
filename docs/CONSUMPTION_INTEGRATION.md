# Food and drink integration

This integration uses the public Human Nature 0.4.1 API and does not require a new Nature release.

## Design

Reuse `humannature:hot_stews` for hot meals and `humannature:calcium_foods` for milk/bone broth. Nature already handles `lit=true` blocks such as the Farmer's Delight Stove, so add no duplicate heat scan or warming loop. Keep the native Farmer's Delight effects unchanged.

Add a separate `humandelight/consumption` datapack directory, matching item IDs by namespace/path. Profiles have `temperature_change` (-1..1 degrees), `toxin_reduction` (0..100 points), `cooldown_ticks` (20..12000; default 200) and `enabled` (default true). Temperature changes approach 37 degrees without crossing it. They never overheat or chill a healthy player. One cooldown is shared by all consumption profiles for each player.

Defaults: melon juice -0.25 degrees, melon popsicle -0.5 degrees, milk bottle -15 toxin points, cocoa -10 toxin points. Cocoa's warming uses Nature's tag and is not applied a second time by the addon. These are initial gameplay tuning values, not health claims.

Apply server-side once on Finish, independently of nutrient reserves, with dead/creative/spectator guards. Read Nature's `general.enableTemperature`, `general.enablePhysiology` and `physiology.enableToxinBuildup` using public loader configuration APIs. Missing/unloaded settings disable the corresponding operation. No reflection, mixin or imports from Nature internals.

Snapshot the consumed item at Start to preserve the last item/container case, discard snapshots on Stop, logout, death and reload. Only consumption completion applies changes. Send changed temperature/toxin values through an addon-owned clientbound payload because Nature API mutators do not synchronize clients. Sync consumption profiles separately for client tooltips on login/reload; disconnect clears tooltip data.

## Implementation sequence

1. Write tests for profile parsing, temperature bounds, cooldown, eligibility, disabled modules, snapshot lifecycle and wire validation; confirm they fail before adding implementation.
2. Add common profile loading, handler and payloads, then thin loader configuration/event/network delegates.
3. Add default profiles and native tag bridges. Extend existing tooltip text and datapack documentation.
4. Run common tests and both loader builds, inspect packaged metadata/presets/API exclusions, and update Jira with measured results. In-game testing remains separate.

Keep the first release version 0.0.1 until an explicit version change is requested. Do not recreate MODLOG.md.
