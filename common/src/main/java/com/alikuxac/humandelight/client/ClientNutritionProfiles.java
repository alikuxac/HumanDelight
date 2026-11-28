package com.alikuxac.humandelight.client;

import com.alikuxac.humandelight.network.SyncNutritionProfilesPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public final class ClientNutritionProfiles {
    private static volatile Map<ResourceLocation, Component> tooltips = Map.of();

    private ClientNutritionProfiles() {}

    public static void accept(SyncNutritionProfilesPayload payload) {
        Map<ResourceLocation, Component> lines = new HashMap<>();
        payload.profiles().forEach((itemId, values) -> lines.put(itemId, Component.translatable(
                "tooltip.humandelight.nutrition", values.calcium(), values.carbohydrates(), values.vitamins())
                .withStyle(ChatFormatting.GRAY)));
        tooltips = Map.copyOf(lines);
    }

    public static Component tooltip(ResourceLocation itemId) {
        return tooltips.get(itemId);
    }

    public static void clear() {
        tooltips = Map.of();
        ClientConsumptionProfiles.clear();
    }
}
