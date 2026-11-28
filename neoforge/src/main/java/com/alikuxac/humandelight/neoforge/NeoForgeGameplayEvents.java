package com.alikuxac.humandelight.neoforge;

import com.alikuxac.humandelight.HumanDelightCommon;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = HumanDelightCommon.MOD_ID)
public final class NeoForgeGameplayEvents {
    private NeoForgeGameplayEvents() {}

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
