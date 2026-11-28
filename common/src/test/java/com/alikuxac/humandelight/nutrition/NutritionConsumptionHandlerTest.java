package com.alikuxac.humandelight.nutrition;

import com.alikuxac.humannature.api.event.NutritionConsumptionEvent;
import com.alikuxac.humannature.api.nutrition.NutritionValues;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NutritionConsumptionHandlerTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void replacesEntireTupleWithoutAddingTagGainsOrMutatingPlayer() {
        var profiles = new NutritionProfiles();
        profiles.replace(Map.of(BuiltInRegistries.ITEM.getKey(Items.APPLE), new NutritionValues(0, 0, 8)));
        var player = mock(Player.class);
        var event = new NutritionConsumptionEvent(player, new ItemStack(Items.APPLE), new NutritionValues(25, 25, 20));
        new NutritionConsumptionHandler(profiles).onConsumption(event);
        assertTrue(event.isOverridden());
        assertEquals(new NutritionValues(0, 0, 8), event.getValues());
        verifyNoInteractions(player);
    }

    @Test
    void leavesUnknownFoodAtCoreFallback() {
        var event = new NutritionConsumptionEvent(mock(Player.class), new ItemStack(Items.APPLE), new NutritionValues(0, 0, 20));
        new NutritionConsumptionHandler(new NutritionProfiles()).onConsumption(event);
        assertFalse(event.isOverridden());
        assertEquals(event.getDefaultValues(), event.getValues());
    }

    @Test
    void explicitZeroSuppressesFallback() {
        var profiles = new NutritionProfiles();
        profiles.replace(Map.of(BuiltInRegistries.ITEM.getKey(Items.APPLE), new NutritionValues(0, 0, 0)));
        var event = new NutritionConsumptionEvent(mock(Player.class), new ItemStack(Items.APPLE), new NutritionValues(25, 25, 20));
        new NutritionConsumptionHandler(profiles).onConsumption(event);
        assertTrue(event.isOverridden());
        assertEquals(new NutritionValues(0, 0, 0), event.getValues());
    }
}
