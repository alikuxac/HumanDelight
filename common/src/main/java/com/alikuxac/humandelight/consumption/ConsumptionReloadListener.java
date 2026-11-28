package com.alikuxac.humandelight.consumption;

import com.alikuxac.humandelight.HumanDelightCommon;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.Map;

public final class ConsumptionReloadListener extends SimpleJsonResourceReloadListener {
    private final ConsumptionProfiles profiles;
    private final Runnable clearPending;

    public ConsumptionReloadListener(ConsumptionProfiles profiles, Runnable clearPending) {
        super(new Gson(), "humandelight/consumption");
        this.profiles = profiles;
        this.clearPending = clearPending;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> entries, ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, ConsumptionProfile> loaded = new HashMap<>();
        entries.forEach((id, json) -> {
            try {
                var profile = ConsumptionProfile.parse(json);
                if (profile.isEmpty()) return;
                if (!BuiltInRegistries.ITEM.containsKey(id)) throw new IllegalArgumentException("Unknown item");
                loaded.put(id, profile.get());
            } catch (RuntimeException ex) {
                HumanDelightCommon.LOGGER.warn("Invalid consumption profile {}: {}", id, ex.getMessage());
            }
        });
        profiles.replace(loaded);
        clearPending.run();
        HumanDelightCommon.LOGGER.info("Loaded {} Human Delight consumption profiles", loaded.size());
    }
}
