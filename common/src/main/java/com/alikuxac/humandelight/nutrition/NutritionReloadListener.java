package com.alikuxac.humandelight.nutrition;

import com.alikuxac.humandelight.HumanDelightCommon;
import com.alikuxac.humannature.api.nutrition.NutritionValues;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.Map;

public final class NutritionReloadListener extends SimpleJsonResourceReloadListener {
    public static final String DIRECTORY = "humandelight/nutrition";
    private final NutritionProfiles profiles;

    public NutritionReloadListener(NutritionProfiles profiles) {
        super(new Gson(), DIRECTORY);
        this.profiles = profiles;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resources, ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, NutritionValues> loaded = new HashMap<>();
        resources.forEach((itemId, json) -> {
            try {
                var values = NutritionProfileParser.parse(json);
                if (values.isEmpty()) return;
                if (!BuiltInRegistries.ITEM.containsKey(itemId)) {
                    HumanDelightCommon.LOGGER.warn("Skipping nutrition profile for missing item {}", itemId);
                    return;
                }
                loaded.put(itemId, values.get());
            } catch (RuntimeException ex) {
                HumanDelightCommon.LOGGER.warn("Invalid nutrition profile {}: {}", itemId, ex.getMessage());
            }
        });
        profiles.replace(loaded);
        HumanDelightCommon.LOGGER.info("Loaded {} Human Delight nutrition profiles", loaded.size());
    }
}
