package com.alikuxac.humandelight.forge;

import com.alikuxac.humandelight.HumanDelightCommon;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HumanDelightCommon.MOD_ID)
public final class ForgeGameplayEvents {
    private ForgeGameplayEvents() {}

    @SubscribeEvent
    public static void onStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof Player player) HumanDelightCommon.CONSUMPTION.onStart(player, event.getItem());
    }

    @SubscribeEvent
    public static void onStop(LivingEntityUseItemEvent.Stop event) {
        if (event.getEntity() instanceof Player player) HumanDelightCommon.CONSUMPTION.onStop(player);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof Player player) HumanDelightCommon.CONSUMPTION.onFinish(player, event.getItem());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        HumanDelightCommon.CONSUMPTION.clear(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            HumanDelightCommon.CONSUMPTION.clear(player.getUUID());
        }
    }
}
