package com.alikuxac.humandelight.neoforge;

import com.alikuxac.humandelight.consumption.NatureFeatures;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;

final class NeoForgeNatureSettings {
    private static volatile ModConfig serverConfig;

    private NeoForgeNatureSettings() {}

    static void register() {
        ModList.get().getModContainerById("humannature").ifPresent(container -> {
            var bus = container.getEventBus();
            if (bus == null) return;
            bus.addListener(NeoForgeNatureSettings::onLoading);
            bus.addListener(NeoForgeNatureSettings::onReloading);
            bus.addListener(NeoForgeNatureSettings::onUnloading);
        });
    }

    private static void onLoading(ModConfigEvent.Loading event) { update(event.getConfig()); }
    private static void onReloading(ModConfigEvent.Reloading event) { update(event.getConfig()); }

    private static void update(ModConfig config) {
        if ("humannature".equals(config.getModId()) && config.getType() == ModConfig.Type.SERVER) serverConfig = config;
    }

    private static void onUnloading(ModConfigEvent.Unloading event) {
        if (event.getConfig() == serverConfig) serverConfig = null;
    }

    static NatureFeatures current() {
        var config = serverConfig;
        if (config == null || config.getLoadedConfig() == null) return NatureFeatures.DISABLED;
        var data = config.getLoadedConfig().config();
        return NatureFeatures.read(key -> data.get(key));
    }
}
