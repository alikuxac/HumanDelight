package com.alikuxac.humandelight.neoforge;

import com.alikuxac.humandelight.HumanDelightCommon;
import com.alikuxac.humandelight.neoforge.network.NeoForgeNetwork;
import com.alikuxac.humandelight.network.SyncNutritionProfilesPayload;
import com.alikuxac.humandelight.nutrition.NutritionReloadListener;
import com.alikuxac.humandelight.consumption.ConsumptionReloadListener;
import com.alikuxac.humandelight.network.SyncConsumptionProfilesPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Map;

@Mod(HumanDelightCommon.MOD_ID)
public final class HumanDelightNeoForge {
    public HumanDelightNeoForge(IEventBus modBus, ModContainer container) {
        NeoForgeNatureSettings.register();
        HumanDelightCommon.configureConsumption(NeoForgeNatureSettings::current, (player, state) -> {
            if (player instanceof ServerPlayer serverPlayer) PacketDistributor.sendToPlayer(serverPlayer, state);
        });
        HumanDelightCommon.init();
        modBus.addListener(NeoForgeNetwork::registerPayloads);
        NeoForge.EVENT_BUS.addListener(HumanDelightNeoForge::onAddReloadListeners);
        NeoForge.EVENT_BUS.addListener(HumanDelightNeoForge::onDatapackSync);
        NeoForge.EVENT_BUS.addListener(HumanDelightNeoForge::onServerStopped);
    }

    private static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new NutritionReloadListener(HumanDelightCommon.SERVER_PROFILES));
        event.addListener(new ConsumptionReloadListener(HumanDelightCommon.CONSUMPTION_PROFILES,
                HumanDelightCommon.CONSUMPTION::clearPending));
    }

    private static void onDatapackSync(OnDatapackSyncEvent event) {
        var payload = new SyncNutritionProfilesPayload(HumanDelightCommon.SERVER_PROFILES.snapshot());
        var consumption = new SyncConsumptionProfilesPayload(HumanDelightCommon.CONSUMPTION_PROFILES.snapshot());
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, payload, consumption));
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        HumanDelightCommon.SERVER_PROFILES.replace(Map.of());
        HumanDelightCommon.CONSUMPTION_PROFILES.replace(Map.of());
        HumanDelightCommon.CONSUMPTION.clear();
    }
}
