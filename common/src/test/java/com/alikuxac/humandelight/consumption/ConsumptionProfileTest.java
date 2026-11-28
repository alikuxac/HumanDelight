package com.alikuxac.humandelight.consumption;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ConsumptionProfileTest {
    @Test
    void readsPartialProfileWithDefaultCooldown() {
        var profile = ConsumptionProfile.parse(JsonParser.parseString("{\"temperature_change\":-0.25}")).orElseThrow();
        assertEquals(-0.25f, profile.temperatureChange());
        assertEquals(0, profile.toxinReduction());
        assertEquals(200, profile.cooldownTicks());
    }

    @Test
    void disabledAndZeroProfilesAreDifferent() {
        assertTrue(ConsumptionProfile.parse(JsonParser.parseString("{\"enabled\":false}")).isEmpty());
        assertTrue(ConsumptionProfile.parse(JsonParser.parseString("{}" )).isPresent());
    }

    @Test
    void temperatureMovesTowardsBaselineWithoutCrossing() {
        assertEquals(37, new ConsumptionProfile(0.5f, 0, 200).temperatureAfter(36.9f));
        assertEquals(38, new ConsumptionProfile(0.5f, 0, 200).temperatureAfter(38));
        assertEquals(37, new ConsumptionProfile(-0.5f, 0, 200).temperatureAfter(37.1f));
        assertEquals(36, new ConsumptionProfile(-0.5f, 0, 200).temperatureAfter(36));
        assertEquals(38.5f, new ConsumptionProfile(-0.5f, 0, 200).temperatureAfter(39));
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "[]", "{\"typo\":1}", "{\"enabled\":\"false\"}",
            "{\"temperature_change\":2}", "{\"temperature_change\":-2}",
            "{\"temperature_change\":\"0.1\"}", "{\"toxin_reduction\":-1}",
            "{\"toxin_reduction\":101}", "{\"cooldown_ticks\":0}",
            "{\"cooldown_ticks\":12001}", "{\"cooldown_ticks\":20.5}"})
    void rejectsUnsafeOrMistypedProfiles(String json) {
        assertThrows(JsonParseException.class, () -> ConsumptionProfile.parse(JsonParser.parseString(json)));
    }

    @Test
    void directConstructionRejectsNonFiniteNumbers() {
        assertThrows(IllegalArgumentException.class, () -> new ConsumptionProfile(Float.NaN, 0, 200));
        assertThrows(IllegalArgumentException.class, () -> new ConsumptionProfile(0, Float.POSITIVE_INFINITY, 200));
    }

    @Test
    void configurationIsFailClosedAndCombinesPhysiologyWithToxins() {
        assertEquals(NatureFeatures.DISABLED, NatureFeatures.read(key -> null));
        var disabledPhysiology = NatureFeatures.read(key -> !key.equals("general.enablePhysiology"));
        assertTrue(disabledPhysiology.temperature());
        assertFalse(disabledPhysiology.toxins());
    }
}
