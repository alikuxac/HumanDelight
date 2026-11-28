package com.alikuxac.humandelight.nutrition;

import com.alikuxac.humannature.api.nutrition.NutritionValues;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

public final class NutritionProfileParser {
    private static final Set<String> FIELDS = Set.of("enabled", "calcium", "carbohydrates", "vitamins");

    private NutritionProfileParser() {}

    public static Optional<NutritionValues> parse(JsonElement json) {
        if (json == null || !json.isJsonObject()) {
            throw new JsonParseException("Nutrition profile must be an object");
        }
        JsonObject object = json.getAsJsonObject();
        for (String key : object.keySet()) {
            if (!FIELDS.contains(key)) throw new JsonParseException("Unknown nutrition field: " + key);
        }
        if (object.has("enabled")) {
            JsonElement enabled = object.get("enabled");
            if (!enabled.isJsonPrimitive() || !enabled.getAsJsonPrimitive().isBoolean()) {
                throw new JsonParseException("enabled must be a boolean");
            }
            if (!enabled.getAsBoolean()) return Optional.empty();
        }
        return Optional.of(new NutritionValues(
                readGain(object, "calcium"), readGain(object, "carbohydrates"), readGain(object, "vitamins")));
    }

    private static int readGain(JsonObject object, String key) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new JsonParseException(key + " must be an integer from 0 to 100");
        }
        try {
            int value = new BigDecimal(element.getAsString()).intValueExact();
            if (value < 0 || value > 100) throw new ArithmeticException("out of range");
            return value;
        } catch (ArithmeticException | NumberFormatException ex) {
            throw new JsonParseException(key + " must be an integer from 0 to 100", ex);
        }
    }
}
