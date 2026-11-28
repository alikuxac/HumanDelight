package com.alikuxac.humandelight.consumption;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

public record ConsumptionProfile(float temperatureChange, float toxinReduction, int cooldownTicks) {
    private static final Set<String> FIELDS = Set.of("enabled", "temperature_change", "toxin_reduction", "cooldown_ticks");

    public ConsumptionProfile {
        if (!Float.isFinite(temperatureChange) || Math.abs(temperatureChange) > 1
                || !Float.isFinite(toxinReduction) || toxinReduction < 0 || toxinReduction > 100
                || cooldownTicks < 20 || cooldownTicks > 12000) {
            throw new IllegalArgumentException("Invalid consumption profile limits");
        }
    }

    public float temperatureAfter(float current) {
        if (!Float.isFinite(current)) return current;
        if (temperatureChange > 0 && current < 37) return Math.min(37, current + temperatureChange);
        if (temperatureChange < 0 && current > 37) return Math.max(37, current + temperatureChange);
        return current;
    }

    public static Optional<ConsumptionProfile> parse(JsonElement json) {
        if (json == null || !json.isJsonObject()) throw new JsonParseException("Consumption profile must be an object");
        var object = json.getAsJsonObject();
        for (String field : object.keySet()) {
            if (!FIELDS.contains(field)) throw new JsonParseException("Unknown consumption field: " + field);
        }
        if (object.has("enabled")) {
            var enabled = object.get("enabled");
            if (!enabled.isJsonPrimitive() || !enabled.getAsJsonPrimitive().isBoolean()) {
                throw new JsonParseException("enabled must be boolean");
            }
            if (!enabled.getAsBoolean()) return Optional.empty();
        }
        try {
            float temperature = number(object.get("temperature_change"), 0).floatValue();
            float toxin = number(object.get("toxin_reduction"), 0).floatValue();
            int cooldown = number(object.get("cooldown_ticks"), 200).intValueExact();
            return Optional.of(new ConsumptionProfile(temperature, toxin, cooldown));
        } catch (IllegalArgumentException | ArithmeticException ex) {
            throw new JsonParseException("Invalid consumption profile: " + ex.getMessage(), ex);
        }
    }

    private static BigDecimal number(JsonElement element, int fallback) {
        if (element == null) return BigDecimal.valueOf(fallback);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new JsonParseException("Consumption values must be numbers");
        }
        return new BigDecimal(element.getAsString());
    }
}
