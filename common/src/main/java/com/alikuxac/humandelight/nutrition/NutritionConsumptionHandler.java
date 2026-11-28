package com.alikuxac.humandelight.nutrition;

import com.alikuxac.humannature.api.event.NutritionConsumptionEvent;
import net.minecraft.core.registries.BuiltInRegistries;

public final class NutritionConsumptionHandler {
    private final NutritionProfiles profiles;

    public NutritionConsumptionHandler(NutritionProfiles profiles) {
        this.profiles = profiles;
    }

    public void onConsumption(NutritionConsumptionEvent event) {
        var stack = event.getStack();
        if (stack.isEmpty()) return;
        var values = profiles.find(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if (values != null) event.setValues(values);
    }
}
