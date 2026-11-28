package com.alikuxac.humandelight.network;

import com.alikuxac.humandelight.HumanDelightCommon;
import com.alikuxac.humandelight.nutrition.NutritionProfiles;
import com.alikuxac.humannature.api.nutrition.NutritionValues;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public record SyncNutritionProfilesPayload(Map<ResourceLocation, NutritionValues> profiles) implements CustomPacketPayload {
    public static final Type<SyncNutritionProfilesPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(HumanDelightCommon.MOD_ID, "nutrition_profiles"));
    public static final StreamCodec<FriendlyByteBuf, SyncNutritionProfilesPayload> STREAM_CODEC = StreamCodec.ofMember(
            SyncNutritionProfilesPayload::write, SyncNutritionProfilesPayload::read);

    public SyncNutritionProfilesPayload {
        profiles = NutritionProfiles.checkedCopy(profiles);
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(profiles.size());
        profiles.forEach((itemId, values) -> {
            buffer.writeUtf(itemId.toString(), NutritionProfiles.MAX_ITEM_ID_LENGTH);
            buffer.writeByte(values.calcium());
            buffer.writeByte(values.carbohydrates());
            buffer.writeByte(values.vitamins());
        });
    }

    private static SyncNutritionProfilesPayload read(FriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        if (count < 0 || count > NutritionProfiles.MAX_PROFILES) {
            throw new IllegalArgumentException("Invalid nutrition profile count: " + count);
        }
        Map<ResourceLocation, NutritionValues> profiles = new HashMap<>();
        for (int i = 0; i < count; i++) {
            var id = ResourceLocation.tryParse(buffer.readUtf(NutritionProfiles.MAX_ITEM_ID_LENGTH));
            if (id == null) throw new IllegalArgumentException("Invalid nutrition item ID");
            var values = new NutritionValues(readGain(buffer), readGain(buffer), readGain(buffer));
            if (profiles.put(id, values) != null) {
                throw new IllegalArgumentException("Duplicate nutrition item ID: " + id);
            }
        }
        return new SyncNutritionProfilesPayload(profiles);
    }

    private static int readGain(FriendlyByteBuf buffer) {
        int value = buffer.readUnsignedByte();
        if (value > 100) throw new IllegalArgumentException("Invalid nutrition gain: " + value);
        return value;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
