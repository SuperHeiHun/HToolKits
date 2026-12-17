package com.heihun.toolkits.config;

import com.heihun.toolkits.client.GammaValues;
import com.heihun.toolkits.config.core.OutlineColor;
import com.heihun.toolkits.config.core.HudPosition;
import com.heihun.toolkits.config.core.ReconnectSettings;
import net.minecraftforge.common.ForgeConfigSpec;

public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue HIDE_WEATHER;
    public static final ForgeConfigSpec.BooleanValue CHAT_PREFIX_ENABLED;
    public static final ForgeConfigSpec.BooleanValue PORTAL_INVENTORY_ENABLED;
    public static final ForgeConfigSpec.BooleanValue RECONNECT;
    public static final ForgeConfigSpec.IntValue ATTEMPTS, DELAY;
    public static final ForgeConfigSpec.EnumValue<HudPosition> FPS, COORDS, KILLS, SOULS;
    public static final java.util.EnumMap<com.heihun.toolkits.config.core.TextFilters.Channel, ForgeConfigSpec.ConfigValue<String>> FILTERS =
            new java.util.EnumMap<>(com.heihun.toolkits.config.core.TextFilters.Channel.class);
    public static final ForgeConfigSpec.BooleanValue GAMMA_ENABLED;
    public static final ForgeConfigSpec.DoubleValue GAMMA_VALUE;
    public static final ForgeConfigSpec.BooleanValue ENHANCED_GAMMA_ENABLED;
    public static final ForgeConfigSpec.BooleanValue GAMMA_LOCK_ENABLED;
    public static final ForgeConfigSpec.BooleanValue ORIGINAL_GAMMA_CAPTURED;
    public static final ForgeConfigSpec.DoubleValue ORIGINAL_GAMMA_VALUE;
    public static final ForgeConfigSpec.BooleanValue NIGHT_VISION_ENABLED;
    public static final ForgeConfigSpec.BooleanValue NO_FOG_ENABLED;
    public static final ForgeConfigSpec.BooleanValue MAP_SAFE_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> MAP_SOUND;
    public static final ForgeConfigSpec.BooleanValue OUTLINE_ENABLED;
    public static final ForgeConfigSpec.BooleanValue OUTLINE_RGB;
    public static final ForgeConfigSpec.ConfigValue<String> OUTLINE_COLOR;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Local visual settings. Configuration modification mode can change the local gamma option; real potion effects are never changed.")
                .push("visuals");
        GAMMA_ENABLED = builder.comment("Whether to override gamma in the lightmap.")
                .define("gammaEnabled", false);
        GAMMA_VALUE = builder.comment("Custom gamma: a finite value from -500 to 500. Vanilla slider range is 0 to 1.")
                .defineInRange("gammaValue", GammaValues.DEFAULT_GAMMA, GammaValues.MIN_GAMMA, GammaValues.MAX_GAMMA);
        ENHANCED_GAMMA_ENABLED = builder.comment("Configuration modification mode: write gamma directly to the game's option at runtime instead of only changing the lightmap. Does not actively save options.txt.")
                .define("enhancedGammaEnabled", false);
        GAMMA_LOCK_ENABLED = builder.comment("When configuration modification mode is active, reapply gamma once per second if another mod changes it.")
                .define("gammaLockEnabled", false);
        ORIGINAL_GAMMA_CAPTURED = builder.comment("Internal: whether the original game gamma value has been saved for restoration.")
                .define("originalGammaCaptured", false);
        ORIGINAL_GAMMA_VALUE = builder.comment("Internal: original game gamma value saved before configuration modification mode was applied.")
                .defineInRange("originalGammaValue", 0.5D, 0.0D, 1.0D);
        NIGHT_VISION_ENABLED = builder.comment("Render permanent night vision without adding a potion effect.")
                .define("nightVisionEnabled", false);
        NO_FOG_ENABLED = builder.define("noFogEnabled", false);
        HIDE_WEATHER = builder.define("hideWeather", false);
        OUTLINE_ENABLED = builder.define("blockOutlineEnabled", false);
        OUTLINE_RGB = builder.define("blockOutlineRgb", false);
        OUTLINE_COLOR = builder.comment("方块选中轮廓：RRGGBB 或 RRGGBBAA")
                .define("blockOutlineColor", OutlineColor.format(OutlineColor.DEFAULT), OutlineColor::valid);
        builder.pop();
        builder.comment("Whether to add a colored HToolKits prefix to chat messages.").push("chat");
        CHAT_PREFIX_ENABLED = builder.define("prefixEnabled", true);
        builder.pop();
        builder.comment("Client-only GUI behavior.").push("gui");
        PORTAL_INVENTORY_ENABLED = builder.define("allowInventoryInPortal", false);
        builder.pop();
        builder.comment("Optional Xaero World Map double-click teleport settings.").push("map");
        MAP_SAFE_MODE = builder.comment("Apply Xaero's known-height and map-world connection safeguards even in creative mode. Does not scan blocks or bypass native permissions.")
                .define("safemode", true);
        MAP_SOUND = builder.define("sound", "default", com.heihun.toolkits.config.core.MapSound::valid);
        builder.pop();
        builder.push("reconnect");
        RECONNECT = builder.define("enabled", false);
        ATTEMPTS = builder.comment("重连次数，-1 无限").defineInRange("attempts", 3, -1, ReconnectSettings.MAX_ATTEMPTS);
        DELAY = builder.comment("重连等待秒数").defineInRange("delay", 5, 1, ReconnectSettings.MAX_DELAY);
        builder.pop();
        builder.push("hud");
        FPS = builder.defineEnum("fps", HudPosition.OFF);
        COORDS = builder.defineEnum("coords", HudPosition.OFF);
        KILLS = builder.defineEnum("kills", HudPosition.OFF);
        SOULS = builder.defineEnum("souls", HudPosition.OFF);
        builder.pop();
        builder.push("filters");
        for (var channel : com.heihun.toolkits.config.core.TextFilters.Channel.values())
            FILTERS.put(channel, builder.define(channel.key(), ""));
        builder.pop();
        SPEC = builder.build();
    }

    private ClientConfig() {}
}
