package com.alikuxac.humandelight.client;

import com.alikuxac.humandelight.network.ConsumptionStatePayload;
import com.alikuxac.humandelight.network.SyncConsumptionProfilesPayload;
import com.alikuxac.humannature.api.HumanNatureAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ClientConsumptionProfiles {
    private static final TagKey<Item> HOT = TagKey.create(Registries.ITEM, ResourceLocation.parse("humannature:hot_stews"));
    private static final TagKey<Item> CALCIUM = TagKey.create(Registries.ITEM, ResourceLocation.parse("humannature:calcium_foods"));
    private static final Component HOT_LINE = Component.translatable("tooltip.humandelight.warming_meal").withStyle(ChatFormatting.GOLD);
    private static final Component CALCIUM_LINE = Component.translatable("tooltip.humandelight.calcium_food").withStyle(ChatFormatting.GRAY);
    private static volatile Map<ResourceLocation, List<Component>> tooltips = Map.of();

    private ClientConsumptionProfiles() {}

    public static void accept(SyncConsumptionProfilesPayload payload) {
        Map<ResourceLocation, List<Component>> loaded = new HashMap<>();
        payload.profiles().forEach((id, profile) -> {
            List<Component> lines = new ArrayList<>();
            if (profile.temperatureChange() != 0) {
                String key = profile.temperatureChange() > 0 ? "tooltip.humandelight.warming" : "tooltip.humandelight.cooling";
                lines.add(Component.translatable(key, number(Math.abs(profile.temperatureChange()))).withStyle(ChatFormatting.AQUA));
            }
            if (profile.toxinReduction() > 0) {
                lines.add(Component.translatable("tooltip.humandelight.toxin_reduction", number(profile.toxinReduction())).withStyle(ChatFormatting.GRAY));
            }
            if (!lines.isEmpty()) {
                lines.add(Component.translatable("tooltip.humandelight.consumption_cooldown", number(profile.cooldownTicks() / 20f))
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            loaded.put(id, List.copyOf(lines));
        });
        tooltips = Map.copyOf(loaded);
    }

    private static String number(float value) {
        return new BigDecimal(Float.toString(value)).stripTrailingZeros().toPlainString();
    }

    public static void addTooltips(ItemStack stack, List<Component> tooltip) {
        if (stack.is(HOT)) tooltip.add(HOT_LINE.copy());
        if (stack.is(CALCIUM)) tooltip.add(CALCIUM_LINE.copy());
        var lines = tooltips.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if (lines != null) lines.forEach(line -> tooltip.add(line.copy()));
    }

    public static void applyState(ConsumptionStatePayload payload) {
        if (!HumanNatureAPI.isAvailable()) return;
        var api = HumanNatureAPI.getInstance();
        if (payload.temperatureChanged()) api.getTemperature().setCoreTemperature(payload.playerId(), payload.temperature());
        if (payload.toxinsChanged()) api.getNutrition().setToxinBuildup(payload.playerId(), payload.toxins());
    }

    public static void clear() { tooltips = Map.of(); }
}
