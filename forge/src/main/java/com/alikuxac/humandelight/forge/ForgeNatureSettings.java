package com.alikuxac.humandelight.forge;

import com.alikuxac.humandelight.consumption.NatureFeatures;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;

import java.util.Set;

final class ForgeNatureSettings {
    private ForgeNatureSettings() {}

    static NatureFeatures current() {
        for (var config : ConfigTracker.INSTANCE.configSets().getOrDefault(ModConfig.Type.SERVER, Set.of())) {
            if (!"humannature".equals(config.getModId())) continue;
            var data = config.getConfigData();
            if (data == null) return NatureFeatures.DISABLED;
            return NatureFeatures.read(key -> data.get(key));
        }
        return NatureFeatures.DISABLED;
    }
}
