package com.alikuxac.humandelight.neoforge.client;

import com.alikuxac.humandelight.HumanDelightCommon;
import com.alikuxac.humandelight.client.ClientNutritionProfiles;
import com.alikuxac.humandelight.client.NutritionTooltipHandler;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = HumanDelightCommon.MOD_ID, value = Dist.CLIENT)
public final class NeoForgeClientEvents {
    private NeoForgeClientEvents() {}

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        NutritionTooltipHandler.onTooltip(event.getItemStack(), event.getToolTip());
    }

    @SubscribeEvent
    public static void onDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientNutritionProfiles.clear();
    }
}
