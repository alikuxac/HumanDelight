package com.alikuxac.humandelight.network;

import com.alikuxac.humandelight.HumanDelightCommon;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import java.util.UUID;

public record ConsumptionStatePayload(UUID playerId, boolean temperatureChanged, float temperature, boolean toxinsChanged, float toxins)
        implements CustomPacketPayload {
    public static final Type<ConsumptionStatePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(HumanDelightCommon.MOD_ID, "consumption_state"));
    public static final StreamCodec<FriendlyByteBuf, ConsumptionStatePayload> STREAM_CODEC = StreamCodec.ofMember(
            ConsumptionStatePayload::write, ConsumptionStatePayload::read);

    public ConsumptionStatePayload {
        Objects.requireNonNull(playerId, "playerId");
        if ((!temperatureChanged && !toxinsChanged)
                || (temperatureChanged && (!Float.isFinite(temperature) || temperature < 20 || temperature > 50))
                || (toxinsChanged && (!Float.isFinite(toxins) || toxins < 0 || toxins > 100))) {
            throw new IllegalArgumentException("Invalid consumption state");
        }
        if (!temperatureChanged) temperature = 0;
        if (!toxinsChanged) toxins = 0;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(playerId);
        buffer.writeByte((temperatureChanged ? 1 : 0) | (toxinsChanged ? 2 : 0));
        if (temperatureChanged) buffer.writeFloat(temperature);
        if (toxinsChanged) buffer.writeFloat(toxins);
    }

    private static ConsumptionStatePayload read(FriendlyByteBuf buffer) {
        UUID playerId = buffer.readUUID();
        int mask = buffer.readUnsignedByte();
        if (mask == 0 || (mask & ~3) != 0) throw new IllegalArgumentException("Invalid consumption state mask");
        return new ConsumptionStatePayload(playerId, (mask & 1) != 0, (mask & 1) != 0 ? buffer.readFloat() : 0,
                (mask & 2) != 0, (mask & 2) != 0 ? buffer.readFloat() : 0);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
