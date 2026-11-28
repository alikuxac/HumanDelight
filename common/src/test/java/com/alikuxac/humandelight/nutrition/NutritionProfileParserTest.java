package com.alikuxac.humandelight.nutrition;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class NutritionProfileParserTest {
    @Test
    void readsAllThreeGainsIncludingExplicitZeros() {
        var values = NutritionProfileParser.parse(JsonParser.parseString(
                "{\"calcium\":0,\"carbohydrates\":30,\"vitamins\":12}")).orElseThrow();
        assertEquals(0, values.calcium());
        assertEquals(30, values.carbohydrates());
        assertEquals(12, values.vitamins());
    }

    @Test
    void allZerosRemainAnOverride() {
        assertTrue(NutritionProfileParser.parse(JsonParser.parseString(
                "{\"calcium\":0,\"carbohydrates\":0,\"vitamins\":0}")).isPresent());
    }

    @Test
    void disabledProfileReturnsToTagFallback() {
        assertTrue(NutritionProfileParser.parse(JsonParser.parseString("{\"enabled\":false}")).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "[]", "null", "{}", "{\"enabled\":\"false\"}",
            "{\"calcium\":0,\"carbohydrates\":0}",
            "{\"calcium\":-1,\"carbohydrates\":0,\"vitamins\":0}",
            "{\"calcium\":101,\"carbohydrates\":0,\"vitamins\":0}",
            "{\"calcium\":1.5,\"carbohydrates\":0,\"vitamins\":0}",
            "{\"calcium\":\"25\",\"carbohydrates\":0,\"vitamins\":0}",
            "{\"calcium\":true,\"carbohydrates\":0,\"vitamins\":0}",
            "{\"calcium\":4294967296,\"carbohydrates\":0,\"vitamins\":0}",
            "{\"calcium\":0,\"carbohydrates\":0,\"vitamins\":0,\"vitamin\":5}"
    })
    void rejectsMalformedProfiles(String json) {
        assertThrows(JsonParseException.class, () -> NutritionProfileParser.parse(JsonParser.parseString(json)));
    }
}
