package com.alikuxac.humandelight.forge;

import com.alikuxac.humandelight.HumanDelightCommon;
import com.alikuxac.humandelight.forge.network.ForgeNetwork;
import com.alikuxac.humandelight.network.SyncNutritionProfilesPayload;
import com.alikuxac.humandelight.nutrition.NutritionReloadListener;
import com.alikuxac.humandelight.consumption.ConsumptionReloadListener;
import com.alikuxac.humandelight.network.SyncConsumptionProfilesPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.Map;

@Mod(HumanDelightCommon.MOD_ID)
public final class HumanDelightForge {
    public HumanDelightForge(FMLJavaModLoadingContext context) {
        HumanDelightCommon.configureConsumption(ForgeNatureSettings::current, (player, state) -> {
            if (player instanceof ServerPlayer serverPlayer) ForgeNetwork.sendState(serverPlayer, state);
        });
        HumanDelightCommon.init();
        ForgeNetwork.register();
        MinecraftForge.EVENT_BUS.addListener(HumanDelightForge::onAddReloadListeners);
        MinecraftForge.EVENT_BUS.addListener(HumanDelightForge::onDatapackSync);
        MinecraftForge.EVENT_BUS.addListener(HumanDelightForge::onServerStopped);
    }

    private static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new NutritionReloadListener(HumanDelightCommon.SERVER_PROFILES));
        event.addListener(new ConsumptionReloadListener(HumanDelightCommon.CONSUMPTION_PROFILES,
                HumanDelightCommon.CONSUMPTION::clearPending));
    }

    private static void onDatapackSync(OnDatapackSyncEvent event) {
        var payload = new SyncNutritionProfilesPayload(HumanDelightCommon.SERVER_PROFILES.snapshot());
        var consumption = new SyncConsumptionProfilesPayload(HumanDelightCommon.CONSUMPTION_PROFILES.snapshot());
        if (event.getPlayer() != null) {
            ForgeNetwork.send(event.getPlayer(), payload);
            ForgeNetwork.sendProfiles(event.getPlayer(), consumption);
        } else {
            event.getPlayerList().getPlayers().forEach(player -> {
                ForgeNetwork.send(player, payload);
                ForgeNetwork.sendProfiles(player, consumption);
            });
        }
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        HumanDelightCommon.SERVER_PROFILES.replace(Map.of());
        HumanDelightCommon.CONSUMPTION_PROFILES.replace(Map.of());
        HumanDelightCommon.CONSUMPTION.clear();
    }
}
