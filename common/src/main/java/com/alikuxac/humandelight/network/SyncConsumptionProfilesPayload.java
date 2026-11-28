package com.alikuxac.humandelight.network;

import com.alikuxac.humandelight.HumanDelightCommon;
import com.alikuxac.humandelight.consumption.ConsumptionProfile;
import com.alikuxac.humandelight.consumption.ConsumptionProfiles;
import com.alikuxac.humandelight.nutrition.NutritionProfiles;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public record SyncConsumptionProfilesPayload(Map<ResourceLocation, ConsumptionProfile> profiles) implements CustomPacketPayload {
    public static final Type<SyncConsumptionProfilesPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(HumanDelightCommon.MOD_ID, "consumption_profiles"));
    public static final StreamCodec<FriendlyByteBuf, SyncConsumptionProfilesPayload> STREAM_CODEC = StreamCodec.ofMember(
            SyncConsumptionProfilesPayload::write, SyncConsumptionProfilesPayload::read);

    public SyncConsumptionProfilesPayload {
        profiles = ConsumptionProfiles.checkedCopy(profiles);
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(profiles.size());
        profiles.forEach((id, profile) -> {
            buffer.writeUtf(id.toString(), NutritionProfiles.MAX_ITEM_ID_LENGTH);
            buffer.writeFloat(profile.temperatureChange());
            buffer.writeFloat(profile.toxinReduction());
            buffer.writeVarInt(profile.cooldownTicks());
        });
    }

    private static SyncConsumptionProfilesPayload read(FriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        if (count < 0 || count > NutritionProfiles.MAX_PROFILES) throw new IllegalArgumentException("Invalid profile count");
        Map<ResourceLocation, ConsumptionProfile> profiles = new HashMap<>();
        for (int i = 0; i < count; i++) {
            var id = ResourceLocation.tryParse(buffer.readUtf(NutritionProfiles.MAX_ITEM_ID_LENGTH));
            if (id == null) throw new IllegalArgumentException("Invalid item ID");
            var profile = new ConsumptionProfile(buffer.readFloat(), buffer.readFloat(), buffer.readVarInt());
            if (profiles.put(id, profile) != null) throw new IllegalArgumentException("Duplicate item ID");
        }
        return new SyncConsumptionProfilesPayload(profiles);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
