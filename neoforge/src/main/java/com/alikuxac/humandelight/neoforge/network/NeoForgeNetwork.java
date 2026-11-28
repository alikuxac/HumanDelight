package com.alikuxac.humandelight.neoforge.network;

import com.alikuxac.humandelight.client.ClientNutritionProfiles;
import com.alikuxac.humandelight.network.SyncNutritionProfilesPayload;
import com.alikuxac.humandelight.network.SyncConsumptionProfilesPayload;
import com.alikuxac.humandelight.network.ConsumptionStatePayload;
import com.alikuxac.humandelight.client.ClientConsumptionProfiles;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class NeoForgeNetwork {
    private NeoForgeNetwork() {}

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("2");
        registrar.playToClient(SyncNutritionProfilesPayload.TYPE,
                SyncNutritionProfilesPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientNutritionProfiles.accept(payload)));
        registrar.playToClient(SyncConsumptionProfilesPayload.TYPE, SyncConsumptionProfilesPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientConsumptionProfiles.accept(payload)));
        registrar.playToClient(ConsumptionStatePayload.TYPE, ConsumptionStatePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientConsumptionProfiles.applyState(payload)));
    }
}
