package com.alikuxac.humandelight.nutrition;

import com.alikuxac.humannature.api.nutrition.NutritionValues;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public final class NutritionProfiles {
    public static final int MAX_PROFILES = 4096;
    public static final int MAX_ITEM_ID_LENGTH = 128;
    private volatile Map<ResourceLocation, NutritionValues> values = Map.of();

    public NutritionValues find(ResourceLocation itemId) {
        return values.get(itemId);
    }

    public Map<ResourceLocation, NutritionValues> snapshot() {
        return values;
    }

    public void replace(Map<ResourceLocation, NutritionValues> profiles) {
        values = checkedCopy(profiles);
    }

    public static Map<ResourceLocation, NutritionValues> checkedCopy(Map<ResourceLocation, NutritionValues> profiles) {
        if (profiles.size() > MAX_PROFILES) {
            throw new IllegalArgumentException("Too many nutrition profiles; maximum is " + MAX_PROFILES);
        }
        for (ResourceLocation id : profiles.keySet()) {
            if (id.toString().length() > MAX_ITEM_ID_LENGTH) {
                throw new IllegalArgumentException("Nutrition item ID is too long: " + id);
            }
        }
        return Map.copyOf(profiles);
    }
}
