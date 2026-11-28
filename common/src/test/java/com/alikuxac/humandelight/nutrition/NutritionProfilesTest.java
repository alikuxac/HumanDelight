package com.alikuxac.humandelight.nutrition;

import com.alikuxac.humannature.api.nutrition.NutritionValues;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class NutritionProfilesTest {
    private static final ResourceLocation ITEM = ResourceLocation.parse("farmersdelight:cooked_rice");

    @Test
    void reloadReplacesSnapshotAndDropsRemovedOverrides() {
        var profiles = new NutritionProfiles();
        profiles.replace(Map.of(ITEM, new NutritionValues(0, 25, 0)));
        assertEquals(25, profiles.find(ITEM).carbohydrates());
        profiles.replace(Map.of());
        assertNull(profiles.find(ITEM));
    }

    @Test
    void callerCannotMutatePublishedSnapshot() {
        var profiles = new NutritionProfiles();
        var input = new HashMap<ResourceLocation, NutritionValues>();
        input.put(ITEM, new NutritionValues(0, 0, 0));
        profiles.replace(input);
        input.clear();
        assertNotNull(profiles.find(ITEM));
        assertThrows(UnsupportedOperationException.class, () -> profiles.snapshot().clear());
    }

    @Test
    void oversizedReplacementKeepsPreviousSnapshot() {
        var profiles = new NutritionProfiles();
        profiles.replace(Map.of(ITEM, new NutritionValues(0, 25, 0)));
        var oversized = new HashMap<ResourceLocation, NutritionValues>();
        for (int i = 0; i <= NutritionProfiles.MAX_PROFILES; i++) {
            oversized.put(ResourceLocation.parse("test:item_" + i), new NutritionValues(0, 0, 0));
        }
        assertThrows(IllegalArgumentException.class, () -> profiles.replace(oversized));
        assertEquals(25, profiles.find(ITEM).carbohydrates());
    }
}
