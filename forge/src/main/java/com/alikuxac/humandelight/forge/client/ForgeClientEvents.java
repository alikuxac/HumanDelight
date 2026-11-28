package com.alikuxac.humandelight.forge.client;

import com.alikuxac.humandelight.HumanDelightCommon;
import com.alikuxac.humandelight.client.ClientNutritionProfiles;
import com.alikuxac.humandelight.client.NutritionTooltipHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HumanDelightCommon.MOD_ID, value = Dist.CLIENT)
public final class ForgeClientEvents {
    private ForgeClientEvents() {}

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        NutritionTooltipHandler.onTooltip(event.getItemStack(), event.getToolTip());
    }

    @SubscribeEvent
    public static void onDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientNutritionProfiles.clear();
    }
}
