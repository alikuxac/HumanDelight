package com.alikuxac.humandelight;

import com.alikuxac.humandelight.nutrition.NutritionConsumptionHandler;
import com.alikuxac.humandelight.nutrition.NutritionProfiles;
import com.alikuxac.humandelight.consumption.ConsumptionProfiles;
import com.alikuxac.humandelight.consumption.ConsumptionEffectsHandler;
import com.alikuxac.humandelight.consumption.NatureFeatures;
import com.alikuxac.humandelight.network.ConsumptionStatePayload;
import com.alikuxac.humannature.api.HumanNatureAPI;
import com.alikuxac.humannature.api.event.HumanNatureEvents;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import net.minecraft.world.entity.player.Player;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class HumanDelightCommon {
    public static final String MOD_ID = "humandelight";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final NutritionProfiles SERVER_PROFILES = new NutritionProfiles();
    public static final ConsumptionProfiles CONSUMPTION_PROFILES = new ConsumptionProfiles();
    private static Supplier<NatureFeatures> features = () -> NatureFeatures.DISABLED;
    private static BiConsumer<Player, ConsumptionStatePayload> stateSender = (player, state) -> {};
    public static final ConsumptionEffectsHandler CONSUMPTION = new ConsumptionEffectsHandler(
            CONSUMPTION_PROFILES, () -> HumanNatureAPI.isAvailable() ? HumanNatureAPI.getInstance() : null,
            () -> features.get(), (player, state) -> stateSender.accept(player, state));
    private static boolean initialized;

    private HumanDelightCommon() {}

    public static void configureConsumption(Supplier<NatureFeatures> settings, BiConsumer<Player, ConsumptionStatePayload> sender) {
        features = settings;
        stateSender = sender;
    }

    public static synchronized void init() {
        if (initialized) return;
        HumanNatureEvents.registerNutritionConsumptionListener(
                new NutritionConsumptionHandler(SERVER_PROFILES)::onConsumption);
        initialized = true;
    }
}
