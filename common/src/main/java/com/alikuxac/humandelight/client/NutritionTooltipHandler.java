package com.alikuxac.humandelight.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class NutritionTooltipHandler {
    private NutritionTooltipHandler() {}

    public static void onTooltip(ItemStack stack, List<Component> tooltip) {
        if (stack.isEmpty()) return;
        var line = ClientNutritionProfiles.tooltip(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if (line != null) tooltip.add(line.copy());
        ClientConsumptionProfiles.addTooltips(stack, tooltip);
    }
}
