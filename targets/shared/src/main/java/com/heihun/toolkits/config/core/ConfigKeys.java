package com.heihun.toolkits.config.core;

/** Shared typed keys and validation bounds; this package does not depend on feature implementations. */
public final class ConfigKeys {
    public static final double MIN_GAMMA = -500.0D;
    public static final double MAX_GAMMA = 500.0D;
    public static final double DEFAULT_GAMMA = 10.0D;
    public static final double MIN_FREELOOK_DISTANCE = 0.5D;
    public static final double MAX_FREELOOK_DISTANCE = 16.0D;
    public static final double DEFAULT_FREELOOK_DISTANCE = 4.0D;
    public static final double MIN_FREELOOK_SENSITIVITY = 0.05D;
    public static final double MAX_FREELOOK_SENSITIVITY = 5.0D;
    public static final double DEFAULT_FREELOOK_SENSITIVITY = 1.0D;

    public static final ConfigKey<Boolean> GAMMA_ENABLED = ConfigKey.of("htk:gamma.enabled", Boolean.class, false);
    public static final ConfigKey<Double> GAMMA_VALUE = new ConfigKey<Double>("htk:gamma.value", Double.class,
            DEFAULT_GAMMA, value -> Double.isFinite(value) && value >= MIN_GAMMA && value <= MAX_GAMMA);
    public static final ConfigKey<Boolean> GAMMA_ENHANCED = ConfigKey.of("htk:gamma.enhanced", Boolean.class, false);
    public static final ConfigKey<Boolean> GAMMA_LOCK = ConfigKey.of("htk:gamma.lock", Boolean.class, false);
    public static final ConfigKey<Boolean> NIGHT_VISION = ConfigKey.of("htk:night_vision.enabled", Boolean.class, false);
    public static final ConfigKey<Boolean> NO_FOG = ConfigKey.of("htk:no_fog.enabled", Boolean.class, false);
    public static final ConfigKey<Boolean> OUTLINE_ENABLED = ConfigKey.of("htk:block_outline.enabled", Boolean.class, false);
    public static final ConfigKey<Boolean> OUTLINE_RGB = ConfigKey.of("htk:block_outline.rgb", Boolean.class, false);
    public static final ConfigKey<Integer> OUTLINE_COLOR = ConfigKey.of("htk:block_outline.color", Integer.class, OutlineColor.DEFAULT);
    public static final ConfigKey<Boolean> MAP_SAFE_MODE = ConfigKey.of("htk:xaero.safemode", Boolean.class, true);
    public static final ConfigKey<Boolean> FREELOOK_ENABLED = ConfigKey.of("htk:freelook.enabled", Boolean.class, true);
    public static final ConfigKey<Double> FREELOOK_DISTANCE = new ConfigKey<Double>("htk:freelook.distance", Double.class,
            DEFAULT_FREELOOK_DISTANCE, value -> Double.isFinite(value)
                    && value >= MIN_FREELOOK_DISTANCE && value <= MAX_FREELOOK_DISTANCE);
    public static final ConfigKey<Double> FREELOOK_SENSITIVITY = new ConfigKey<Double>("htk:freelook.sensitivity", Double.class,
            DEFAULT_FREELOOK_SENSITIVITY, value -> Double.isFinite(value)
                    && value >= MIN_FREELOOK_SENSITIVITY && value <= MAX_FREELOOK_SENSITIVITY);
    public static final ConfigKey<Boolean> TAB_TPS_TAB = ConfigKey.of("htk:tabtps.tab.enabled", Boolean.class, false);
    public static final ConfigKey<Boolean> TAB_TPS_BOSSBAR = ConfigKey.of("htk:tabtps.bossbar.enabled", Boolean.class, false);
    public static final ConfigKey<Boolean> TAB_TPS_ACTIONBAR = ConfigKey.of("htk:tabtps.actionbar.enabled", Boolean.class, false);
    public static final ConfigKey<Boolean> TAB_TPS_SOURCE = ConfigKey.of("htk:tabtps.source.enabled", Boolean.class, true);

    private ConfigKeys() { }

    public static ConfigSchema visualSchema() {
        return ConfigSchema.builder().add(GAMMA_ENABLED).add(GAMMA_VALUE).add(GAMMA_ENHANCED).add(GAMMA_LOCK)
                .add(NO_FOG).add(OUTLINE_ENABLED).add(OUTLINE_COLOR).add(OUTLINE_RGB)
                .add(NIGHT_VISION).add(MAP_SAFE_MODE).add(FREELOOK_ENABLED).add(FREELOOK_DISTANCE)
                .add(FREELOOK_SENSITIVITY).build();
    }

    public static ConfigSchema clientSchema() {
        return ConfigSchema.builder().add(GAMMA_ENABLED).add(GAMMA_VALUE).add(GAMMA_ENHANCED).add(GAMMA_LOCK)
                .add(NO_FOG).add(OUTLINE_ENABLED).add(OUTLINE_COLOR).add(OUTLINE_RGB)
                .add(NIGHT_VISION).add(MAP_SAFE_MODE).add(FREELOOK_ENABLED).add(FREELOOK_DISTANCE)
                .add(FREELOOK_SENSITIVITY).add(TAB_TPS_TAB).add(TAB_TPS_BOSSBAR)
                .add(TAB_TPS_ACTIONBAR).add(TAB_TPS_SOURCE).build();
    }

    public static ConfigSchema editorSchema() {
        return ConfigSchema.builder().add(GAMMA_ENABLED).add(GAMMA_VALUE).add(GAMMA_ENHANCED).add(GAMMA_LOCK)
                .add(NO_FOG).add(OUTLINE_ENABLED).add(OUTLINE_COLOR).add(OUTLINE_RGB)
                .add(NIGHT_VISION).add(MAP_SAFE_MODE).add(TAB_TPS_TAB).add(TAB_TPS_BOSSBAR)
                .add(TAB_TPS_ACTIONBAR).add(TAB_TPS_SOURCE).build();
    }
}
