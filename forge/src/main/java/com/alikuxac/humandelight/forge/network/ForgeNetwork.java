package com.alikuxac.humandelight.forge.network;

import com.alikuxac.humandelight.HumanDelightCommon;
import com.alikuxac.humandelight.client.ClientNutritionProfiles;
import com.alikuxac.humandelight.network.SyncNutritionProfilesPayload;
import com.alikuxac.humandelight.network.SyncConsumptionProfilesPayload;
import com.alikuxac.humandelight.network.ConsumptionStatePayload;
import com.alikuxac.humandelight.client.ClientConsumptionProfiles;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;

public final class ForgeNetwork {
    private static Channel<CustomPacketPayload> channel;

    private ForgeNetwork() {}

    public static void register() {
        channel = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(HumanDelightCommon.MOD_ID, "main"))
                .networkProtocolVersion(2)
                .payloadChannel()
                .play()
                .clientbound()
                .add(
                SyncNutritionProfilesPayload.TYPE, SyncNutritionProfilesPayload.STREAM_CODEC.cast(),
                (payload, context) -> {
                    context.enqueueWork(() -> {
                        if (context.isClientSide()) ClientNutritionProfiles.accept(payload);
                    });
                    context.setPacketHandled(true);
                })
                .add(SyncConsumptionProfilesPayload.TYPE, SyncConsumptionProfilesPayload.STREAM_CODEC.cast(), (payload, context) -> {
                    context.enqueueWork(() -> {
                        if (context.isClientSide()) ClientConsumptionProfiles.accept(payload);
                    });
                    context.setPacketHandled(true);
                })
                .add(ConsumptionStatePayload.TYPE, ConsumptionStatePayload.STREAM_CODEC.cast(), (payload, context) -> {
                    context.enqueueWork(() -> {
                        if (context.isClientSide()) ClientConsumptionProfiles.applyState(payload);
                    });
                    context.setPacketHandled(true);
                })
                .build();
    }

    public static void send(ServerPlayer player, SyncNutritionProfilesPayload payload) {
        channel.send(payload, player.connection.getConnection());
    }

    public static void sendProfiles(ServerPlayer player, SyncConsumptionProfilesPayload payload) {
        channel.send(payload, player.connection.getConnection());
    }

    public static void sendState(ServerPlayer player, ConsumptionStatePayload payload) {
        channel.send(payload, player.connection.getConnection());
    }
}
