package com.alikuxac.humandelight.consumption;

import com.alikuxac.humandelight.nutrition.NutritionProfiles;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public final class ConsumptionProfiles {
    private volatile Map<ResourceLocation, ConsumptionProfile> profiles = Map.of();

    public ConsumptionProfile find(ResourceLocation id) {
        return profiles.get(id);
    }

    public Map<ResourceLocation, ConsumptionProfile> snapshot() {
        return profiles;
    }

    public void replace(Map<ResourceLocation, ConsumptionProfile> profiles) {
        this.profiles = checkedCopy(profiles);
    }

    public static Map<ResourceLocation, ConsumptionProfile> checkedCopy(Map<ResourceLocation, ConsumptionProfile> profiles) {
        if (profiles.size() > NutritionProfiles.MAX_PROFILES) throw new IllegalArgumentException("Too many consumption profiles");
        for (var id : profiles.keySet()) {
            if (id.toString().length() > NutritionProfiles.MAX_ITEM_ID_LENGTH) throw new IllegalArgumentException("Item ID too long");
        }
        return Map.copyOf(profiles);
    }
}
