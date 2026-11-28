package com.alikuxac.humandelight.consumption;

import java.util.function.Function;

public record NatureFeatures(boolean temperature, boolean toxins) {
    public static final NatureFeatures DISABLED = new NatureFeatures(false, false);

    public static NatureFeatures read(Function<String, Object> config) {
        return new NatureFeatures(Boolean.TRUE.equals(config.apply("general.enableTemperature")),
                Boolean.TRUE.equals(config.apply("general.enablePhysiology"))
                        && Boolean.TRUE.equals(config.apply("physiology.enableToxinBuildup")));
    }
}
