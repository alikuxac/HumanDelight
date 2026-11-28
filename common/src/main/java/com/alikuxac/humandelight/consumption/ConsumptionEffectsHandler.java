package com.alikuxac.humandelight.consumption;

import com.alikuxac.humandelight.network.ConsumptionStatePayload;
import com.alikuxac.humannature.api.HumanNatureAPI;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class ConsumptionEffectsHandler {
    private final ConsumptionProfiles profiles;
    private final Supplier<HumanNatureAPI> api;
    private final Supplier<NatureFeatures> features;
    private final BiConsumer<Player, ConsumptionStatePayload> sync;
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Map<UUID, ItemStack> started = new HashMap<>();

    public ConsumptionEffectsHandler(ConsumptionProfiles profiles, Supplier<HumanNatureAPI> api,
                                     Supplier<NatureFeatures> features, BiConsumer<Player, ConsumptionStatePayload> sync) {
        this.profiles = profiles;
        this.api = api;
        this.features = features;
        this.sync = sync;
    }

    private static boolean eligible(Player player) {
        return player != null && !player.level().isClientSide() && !player.isCreative()
                && !player.isSpectator() && !player.isDeadOrDying();
    }

    public void onStart(Player player, ItemStack stack) {
        if (!eligible(player)) return;
        started.remove(player.getUUID());
        if (!stack.isEmpty() && profiles.find(BuiltInRegistries.ITEM.getKey(stack.getItem())) != null) {
            started.put(player.getUUID(), stack.copy());
        }
    }

    public void onStop(Player player) {
        if (player != null && !player.level().isClientSide()) started.remove(player.getUUID());
    }

    public void onFinish(Player player, ItemStack stack) {
        if (player == null || player.level().isClientSide()) return;
        ItemStack snapshot = started.remove(player.getUUID());
        onConsumption(player, !stack.isEmpty() ? stack : snapshot == null ? ItemStack.EMPTY : snapshot);
    }

    public void onConsumption(Player player, ItemStack stack) {
        if (!eligible(player) || stack.isEmpty()) return;
        var profile = profiles.find(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if (profile == null) return;
        long now = player.level().getGameTime();
        if (now < cooldowns.getOrDefault(player.getUUID(), Long.MIN_VALUE)) return;
        var enabled = features.get();
        boolean canChangeTemperature = enabled.temperature() && profile.temperatureChange() != 0;
        boolean canChangeToxins = enabled.toxins() && profile.toxinReduction() > 0;
        if (!canChangeTemperature && !canChangeToxins) return;
        var access = api.get();
        if (access == null) return;
        float temperature = 0;
        float toxin = 0;
        boolean temperatureChanged = false;
        boolean toxinChanged = false;
        if (canChangeTemperature) {
            var accessor = access.getTemperature();
            float current = accessor.getCoreTemperature(player);
            temperature = profile.temperatureAfter(current);
            temperatureChanged = Float.isFinite(temperature) && temperature != current;
            if (temperatureChanged) accessor.setCoreTemperature(player, temperature);
        }
        if (canChangeToxins) {
            var accessor = access.getNutrition();
            float current = accessor.getToxinBuildup(player);
            toxin = Math.max(0, current - profile.toxinReduction());
            toxinChanged = Float.isFinite(current) && toxin < current;
            if (toxinChanged) accessor.setToxinBuildup(player, toxin);
        }
        if (temperatureChanged || toxinChanged) {
            cooldowns.put(player.getUUID(), now + profile.cooldownTicks());
            sync.accept(player, new ConsumptionStatePayload(player.getUUID(), temperatureChanged, temperature, toxinChanged, toxin));
        }
    }

    public void clear(UUID playerId) {
        started.remove(playerId);
        cooldowns.remove(playerId);
    }

    public void clearPending() {
        started.clear();
    }

    public void clear() {
        started.clear();
        cooldowns.clear();
    }
}
