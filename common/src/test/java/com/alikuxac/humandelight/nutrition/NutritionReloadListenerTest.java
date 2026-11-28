package com.alikuxac.humandelight.nutrition;

import com.alikuxac.humannature.api.nutrition.NutritionValues;
import com.google.gson.JsonParser;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class NutritionReloadListenerTest {
    private static final ResourceLocation APPLE = ResourceLocation.parse("minecraft:apple");

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void appliesReloadAndClearsRemovedEntries() {
        var profiles = new NutritionProfiles();
        var listener = new NutritionReloadListener(profiles);
        listener.apply(Map.of(APPLE, JsonParser.parseString(
                "{\"calcium\":0,\"carbohydrates\":0,\"vitamins\":8}")), mock(ResourceManager.class), mock(ProfilerFiller.class));
        assertEquals(new NutritionValues(0, 0, 8), profiles.find(APPLE));
        listener.apply(Map.of(), mock(ResourceManager.class), mock(ProfilerFiller.class));
        assertNull(profiles.find(APPLE));
    }

    @Test
    void malformedAndDisabledEntriesDoNotKeepOldValues() {
        for (String json : new String[] {"{\"enabled\":false}", "{\"vitamins\":8}"}) {
            var profiles = new NutritionProfiles();
            profiles.replace(Map.of(APPLE, new NutritionValues(0, 0, 20)));
            new NutritionReloadListener(profiles).apply(Map.of(APPLE, JsonParser.parseString(json)),
                    mock(ResourceManager.class), mock(ProfilerFiller.class));
            assertNull(profiles.find(APPLE));
        }
    }

    @Test
    void unknownItemDoesNotResolveToDefaultRegistryItem() {
        var profiles = new NutritionProfiles();
        new NutritionReloadListener(profiles).apply(Map.of(ResourceLocation.parse("missing:food"),
                JsonParser.parseString("{\"calcium\":1,\"carbohydrates\":2,\"vitamins\":3}")),
                mock(ResourceManager.class), mock(ProfilerFiller.class));
        assertTrue(profiles.snapshot().isEmpty());
    }
}
