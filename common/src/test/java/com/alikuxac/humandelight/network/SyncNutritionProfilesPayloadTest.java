package com.alikuxac.humandelight.network;

import com.alikuxac.humannature.api.nutrition.NutritionValues;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SyncNutritionProfilesPayloadTest {
    @Test
    void roundTripsFullTupleIncludingZero() {
        var id = ResourceLocation.parse("farmersdelight:cooked_rice");
        var payload = new SyncNutritionProfilesPayload(Map.of(id, new NutritionValues(0, 25, 0)));
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            SyncNutritionProfilesPayload.STREAM_CODEC.encode(buffer, payload);
            assertEquals(payload, SyncNutritionProfilesPayload.STREAM_CODEC.decode(buffer));
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    @Test
    void emptySnapshotCanClearClientData() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            SyncNutritionProfilesPayload.STREAM_CODEC.encode(buffer, new SyncNutritionProfilesPayload(Map.of()));
            assertTrue(SyncNutritionProfilesPayload.STREAM_CODEC.decode(buffer).profiles().isEmpty());
        } finally {
            buffer.release();
        }
    }

    @Test
    void rejectsNegativeAndOversizedCounts() {
        for (int count : new int[] {-1, 4097}) {
            var buffer = new FriendlyByteBuf(Unpooled.buffer());
            try {
                buffer.writeVarInt(count);
                assertThrows(IllegalArgumentException.class, () -> SyncNutritionProfilesPayload.STREAM_CODEC.decode(buffer));
            } finally {
                buffer.release();
            }
        }
    }

    @Test
    void rejectsOutOfRangeGainsInsteadOfSilentlyClampingWireData() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeVarInt(1);
            buffer.writeUtf("minecraft:apple");
            buffer.writeByte(101);
            buffer.writeByte(0);
            buffer.writeByte(0);
            assertThrows(IllegalArgumentException.class, () -> SyncNutritionProfilesPayload.STREAM_CODEC.decode(buffer));
        } finally {
            buffer.release();
        }
    }

    @Test
    void rejectsDuplicateItemIds() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeVarInt(2);
            for (int i = 0; i < 2; i++) {
                buffer.writeUtf("minecraft:apple");
                buffer.writeByte(0);
                buffer.writeByte(0);
                buffer.writeByte(0);
            }
            assertThrows(IllegalArgumentException.class, () -> SyncNutritionProfilesPayload.STREAM_CODEC.decode(buffer));
        } finally {
            buffer.release();
        }
    }
}
