package com.alikuxac.humandelight.consumption;

import com.alikuxac.humandelight.network.ConsumptionStatePayload;
import com.alikuxac.humannature.api.HumanNatureAPI;
import com.alikuxac.humannature.api.nutrition.INutritionAccessor;
import com.alikuxac.humannature.api.temperature.ITemperatureAccessor;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;

import static org.mockito.Mockito.*;

class ConsumptionEffectsHandlerTest {
    private Player player;
    private Level level;
    private HumanNatureAPI api;
    private ITemperatureAccessor temperature;
    private INutritionAccessor nutrition;
    private ConsumptionProfiles profiles;
    private BiConsumer<Player, ConsumptionStatePayload> sync;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setup() {
        player = mock(Player.class);
        level = mock(Level.class);
        when(player.level()).thenReturn(level);
        when(player.getUUID()).thenReturn(UUID.randomUUID());
        when(level.getGameTime()).thenReturn(1000L);
        api = mock(HumanNatureAPI.class);
        temperature = mock(ITemperatureAccessor.class);
        nutrition = mock(INutritionAccessor.class);
        when(api.getTemperature()).thenReturn(temperature);
        when(api.getNutrition()).thenReturn(nutrition);
        when(temperature.getCoreTemperature(player)).thenReturn(39f);
        when(nutrition.getToxinBuildup(player)).thenReturn(40f);
        profiles = new ConsumptionProfiles();
        profiles.replace(Map.of(BuiltInRegistries.ITEM.getKey(Items.APPLE), new ConsumptionProfile(-0.5f, 15, 200),
                BuiltInRegistries.ITEM.getKey(Items.CARROT), new ConsumptionProfile(-0.25f, 5, 200)));
        sync = mock(BiConsumer.class);
    }

    private ConsumptionEffectsHandler handler(NatureFeatures features) {
        return new ConsumptionEffectsHandler(profiles, () -> api, () -> features, sync);
    }

    @Test
    void changesOnlyTemperatureAndToxinAndSynchronizesOnce() {
        handler(new NatureFeatures(true, true)).onConsumption(player, new ItemStack(Items.APPLE));
        verify(temperature).setCoreTemperature(player, 38.5f);
        verify(nutrition).setToxinBuildup(player, 25f);
        var expectedPayload = new ConsumptionStatePayload(player.getUUID(), true, 38.5f, true, 25f);
        verify(sync).accept(eq(player), eq(expectedPayload));
        verify(nutrition, never()).modifyCalcium(any(Player.class), anyInt());
        verify(nutrition, never()).modifyCarbohydrates(any(Player.class), anyInt());
        verify(nutrition, never()).modifyVitamins(any(Player.class), anyInt());
    }

    @Test
    void cooldownIsSharedAcrossFoodsAndExpiresAtBoundary() {
        var handler = handler(new NatureFeatures(true, true));
        handler.onConsumption(player, new ItemStack(Items.APPLE));
        when(level.getGameTime()).thenReturn(1199L);
        handler.onConsumption(player, new ItemStack(Items.CARROT));
        verify(sync, times(1)).accept(any(), any());
        when(level.getGameTime()).thenReturn(1200L);
        handler.onConsumption(player, new ItemStack(Items.CARROT));
        verify(sync, times(2)).accept(any(), any());
    }

    @Test
    void disabledNatureModulesCannotBeChanged() {
        handler(NatureFeatures.DISABLED).onConsumption(player, new ItemStack(Items.APPLE));
        verifyNoInteractions(api, temperature, nutrition, sync);
    }

    @Test
    void clientCreativeSpectatorAndDeadPlayersAreExcluded() {
        var handler = handler(new NatureFeatures(true, true));
        when(level.isClientSide()).thenReturn(true);
        handler.onConsumption(player, new ItemStack(Items.APPLE));
        when(level.isClientSide()).thenReturn(false);
        when(player.isCreative()).thenReturn(true);
        handler.onConsumption(player, new ItemStack(Items.APPLE));
        when(player.isCreative()).thenReturn(false);
        when(player.isSpectator()).thenReturn(true);
        handler.onConsumption(player, new ItemStack(Items.APPLE));
        when(player.isSpectator()).thenReturn(false);
        when(player.isDeadOrDying()).thenReturn(true);
        handler.onConsumption(player, new ItemStack(Items.APPLE));
        verifyNoInteractions(api, sync);
    }

    @Test
    void unknownFoodDoesNothing() {
        handler(new NatureFeatures(true, true)).onConsumption(player, new ItemStack(Items.BREAD));
        verifyNoInteractions(api, sync);
    }

    @Test
    void noChangeDoesNotSendPacketOrConsumeCooldown() {
        var handler = handler(new NatureFeatures(true, true));
        when(temperature.getCoreTemperature(player)).thenReturn(37f);
        when(nutrition.getToxinBuildup(player)).thenReturn(0f);
        handler.onConsumption(player, new ItemStack(Items.APPLE));
        verifyNoInteractions(sync);
        when(temperature.getCoreTemperature(player)).thenReturn(39f);
        handler.onConsumption(player, new ItemStack(Items.APPLE));
        verify(sync).accept(any(), any());
    }

    @Test
    void startSnapshotPreservesLastItemAndStopDiscardsIt() {
        var handler = handler(new NatureFeatures(true, true));
        var stack = new ItemStack(Items.APPLE);
        handler.onStart(player, stack);
        stack.setCount(0);
        handler.onFinish(player, ItemStack.EMPTY);
        verify(sync).accept(any(), any());
        handler.clear(player.getUUID());
        clearInvocations(sync);
        handler.onStart(player, new ItemStack(Items.APPLE));
        handler.onStop(player);
        handler.onFinish(player, ItemStack.EMPTY);
        verifyNoInteractions(sync);
    }
}
