package com.alikuxac.humandelight.consumption;

import com.alikuxac.humandelight.network.ConsumptionStatePayload;
import com.alikuxac.humandelight.network.SyncConsumptionProfilesPayload;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ConsumptionNetworkTest {
    @Test
    void profilesRoundTripAndEmptyPayloadCanClearClient() {
        var payload = new SyncConsumptionProfilesPayload(Map.of(ResourceLocation.parse("farmersdelight:melon_juice"),
                new ConsumptionProfile(-0.25f, 0, 200)));
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            SyncConsumptionProfilesPayload.STREAM_CODEC.encode(buffer, payload);
            assertEquals(payload, SyncConsumptionProfilesPayload.STREAM_CODEC.decode(buffer));
            SyncConsumptionProfilesPayload.STREAM_CODEC.encode(buffer, new SyncConsumptionProfilesPayload(Map.of()));
            assertTrue(SyncConsumptionProfilesPayload.STREAM_CODEC.decode(buffer).profiles().isEmpty());
        } finally {
            buffer.release();
        }
    }

    @Test
    void profilePayloadRejectsOversizedCountAndInvalidValues() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeVarInt(4097);
            assertThrows(IllegalArgumentException.class, () -> SyncConsumptionProfilesPayload.STREAM_CODEC.decode(buffer));
            buffer.clear();
            buffer.writeVarInt(1);
            buffer.writeUtf("farmersdelight:melon_juice");
            buffer.writeFloat(Float.NaN);
            buffer.writeFloat(0);
            buffer.writeVarInt(200);
            assertThrows(IllegalArgumentException.class, () -> SyncConsumptionProfilesPayload.STREAM_CODEC.decode(buffer));
        } finally {
            buffer.release();
        }
    }

    @Test
    void stateRoundTripsWithOnlyChangedFields() {
        var payload = new ConsumptionStatePayload(UUID.randomUUID(), true, 37.5f, false, 0);
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            ConsumptionStatePayload.STREAM_CODEC.encode(buffer, payload);
            assertEquals(payload, ConsumptionStatePayload.STREAM_CODEC.decode(buffer));
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    @Test
    void stateRejectsEmptyMaskNonFiniteAndOutOfRangeValues() {
        var id = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> new ConsumptionStatePayload(id, false, 0, false, 0));
        assertThrows(IllegalArgumentException.class, () -> new ConsumptionStatePayload(id, true, Float.NaN, false, 0));
        assertThrows(IllegalArgumentException.class, () -> new ConsumptionStatePayload(id, false, 0, true, 101));
    }

    @Test
    void replacingProfilesDropsRemovedDataAndCopiesInput() {
        var profiles = new ConsumptionProfiles();
        var id = ResourceLocation.parse("farmersdelight:milk_bottle");
        profiles.replace(Map.of(id, new ConsumptionProfile(0, 15, 200)));
        assertEquals(15, profiles.find(id).toxinReduction());
        assertThrows(UnsupportedOperationException.class, () -> profiles.snapshot().clear());
        profiles.replace(Map.of());
        assertNull(profiles.find(id));
    }
}
