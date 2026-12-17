package com.heihun.toolkits.client;

import com.heihun.toolkits.config.ClientConfig;
import com.heihun.toolkits.config.core.HudPosition;
import com.heihun.toolkits.config.core.ReconnectSettings;
import com.heihun.toolkits.config.core.TextFilters;
import com.heihun.toolkits.config.core.OutlineColor;
import com.heihun.toolkits.config.core.MapSound;
import com.heihun.toolkits.module.BlockOutlineModule;
import com.heihun.toolkits.module.BuiltinModuleRuntime;

public final class ClientState {
    private static volatile ReconnectSettings reconnect = ReconnectSettings.DEFAULT;
    public static ReconnectSettings getReconnect() { return reconnect; }

    public static void setReconnect(String key, int value) {
        saveMisc(filters.draft(), fps, coords, kills, souls, hideWeather, reconnect.with(key, value));
    }

    private static void writeReconnect(ReconnectSettings settings) {
        ClientConfig.RECONNECT.set(settings.enabled);
        ClientConfig.ATTEMPTS.set(settings.attempts);
        ClientConfig.DELAY.set(settings.delay);
    }

    private static volatile HudPosition fps = HudPosition.OFF, coords = HudPosition.OFF;
    private static volatile HudPosition kills = HudPosition.OFF, souls = HudPosition.OFF;
    public static HudPosition getKillsPosition() { return kills; }
    public static HudPosition getSoulsPosition() { return souls; }
    private static volatile boolean hideWeather;
    private static volatile boolean chatPrefixEnabled;
    private static volatile boolean portalInventoryEnabled;
    public static HudPosition getFpsPosition() { return fps; }
    public static HudPosition getCoordsPosition() { return coords; }
    public static boolean isWeatherHidden() { return hideWeather; }
    public static boolean isChatPrefixEnabled() { return chatPrefixEnabled; }
    public static boolean isPortalInventoryEnabled() { return portalInventoryEnabled; }

    public static void setChatPrefixEnabled(boolean enabled) {
        ClientConfig.CHAT_PREFIX_ENABLED.set(enabled);
        ClientConfig.SPEC.save();
        chatPrefixEnabled = enabled;
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc != null && mc.gui != null) mc.gui.getChat().rescaleChat();
    }

    public static void setPortalInventoryEnabled(boolean enabled) {
        ClientConfig.PORTAL_INVENTORY_ENABLED.set(enabled);
        ClientConfig.SPEC.save();
        portalInventoryEnabled = enabled;
    }

    public static void setHud(String key, HudPosition position) {
        switch (key) {
            case "fps" -> saveMisc(filters.draft(), position, coords, hideWeather);
            case "coords" -> saveMisc(filters.draft(), fps, position, hideWeather);
            case "kills" -> saveMisc(filters.draft(), fps, coords, position, souls, hideWeather, reconnect);
            case "souls" -> saveMisc(filters.draft(), fps, coords, kills, position, hideWeather, reconnect);
            default -> throw new IllegalArgumentException("未知 HUD 项目");
        }
    }

    public static void setHideWeather(boolean hide) { saveMisc(filters.draft(), fps, coords, hide); }

    private static volatile TextFilters filters = new TextFilters(java.util.Map.of());
    public static TextFilters getFilters() { return filters; }

    public static void saveFilters(java.util.Map<TextFilters.Channel, String> draft) {
        saveMisc(draft, fps, coords, hideWeather);
    }

    public static void saveMisc(java.util.Map<TextFilters.Channel, String> draft, HudPosition nextFps,
                                HudPosition nextCoords, boolean hide) {
        saveMisc(draft, nextFps, nextCoords, kills, souls, hide, reconnect);
    }

    public static void saveMisc(java.util.Map<TextFilters.Channel, String> draft, HudPosition nextFps,
                                HudPosition nextCoords, HudPosition nextKills, HudPosition nextSouls,
                                boolean hide, ReconnectSettings nextReconnect) {
        var next = new TextFilters(draft);
        var previous = filters.draft();
        try {
            writeReconnect(nextReconnect);
            ClientConfig.FPS.set(nextFps);
            ClientConfig.COORDS.set(nextCoords);
            ClientConfig.KILLS.set(nextKills);
            ClientConfig.SOULS.set(nextSouls);
            ClientConfig.HIDE_WEATHER.set(hide);
            next.draft().forEach((channel, value) -> ClientConfig.FILTERS.get(channel).set(value));
            ClientConfig.SPEC.save();
            fps = nextFps;
            coords = nextCoords;
            kills = nextKills;
            souls = nextSouls;
            hideWeather = hide;
            filters = next;
            reconnect = nextReconnect;
        } catch (RuntimeException error) {
            writeReconnect(reconnect);
            ClientConfig.FPS.set(fps);
            ClientConfig.COORDS.set(coords);
            ClientConfig.KILLS.set(kills);
            ClientConfig.SOULS.set(souls);
            ClientConfig.HIDE_WEATHER.set(hideWeather);
            previous.forEach((channel, value) -> ClientConfig.FILTERS.get(channel).set(value));
            throw error;
        }
    }
    private static volatile boolean gammaEnabled;
    private static volatile double gammaValue = GammaValues.DEFAULT_GAMMA;
    private static volatile boolean enhancedGammaEnabled;
    private static volatile boolean gammaLockEnabled;
    private static volatile boolean originalGammaCaptured;
    private static volatile double originalGammaValue = 0.5D;
    private static volatile boolean nightVisionEnabled;
    private static volatile boolean noFogEnabled;
    private static volatile boolean mapSafeMode = true;
    private static volatile String mapSound = MapSound.DEFAULT;
    private static volatile boolean outlineEnabled;
    private static volatile boolean outlineRgb;
    private static volatile int outlineColor = OutlineColor.DEFAULT;

    private ClientState() {}

    public static void loadConfig() {
        reconnect = new ReconnectSettings(ClientConfig.RECONNECT.get(), ClientConfig.ATTEMPTS.get(), ClientConfig.DELAY.get());
        fps = ClientConfig.FPS.get();
        coords = ClientConfig.COORDS.get();
        kills = ClientConfig.KILLS.get();
        souls = ClientConfig.SOULS.get();
        hideWeather = ClientConfig.HIDE_WEATHER.get();
        chatPrefixEnabled = ClientConfig.CHAT_PREFIX_ENABLED.get();
        portalInventoryEnabled = ClientConfig.PORTAL_INVENTORY_ENABLED.get();
        var rules = new java.util.EnumMap<TextFilters.Channel, String>(TextFilters.Channel.class);
        ClientConfig.FILTERS.forEach((channel, config) -> rules.put(channel, config.get()));
        filters = new TextFilters(rules);
        gammaEnabled = ClientConfig.GAMMA_ENABLED.get();
        double configuredGamma = ClientConfig.GAMMA_VALUE.get();
        gammaValue = GammaValues.isValid(configuredGamma) ? configuredGamma : GammaValues.DEFAULT_GAMMA;
        enhancedGammaEnabled = ClientConfig.ENHANCED_GAMMA_ENABLED.get();
        gammaLockEnabled = ClientConfig.GAMMA_LOCK_ENABLED.get();
        double configuredOriginalGamma = ClientConfig.ORIGINAL_GAMMA_VALUE.get();
        originalGammaValue = GammaValues.isVanillaGamma(configuredOriginalGamma) ? configuredOriginalGamma : 0.5D;
        originalGammaCaptured = ClientConfig.ORIGINAL_GAMMA_CAPTURED.get()
                && GammaValues.isVanillaGamma(configuredOriginalGamma);
        nightVisionEnabled = ClientConfig.NIGHT_VISION_ENABLED.get();
        noFogEnabled = ClientConfig.NO_FOG_ENABLED.get();
        mapSafeMode = ClientConfig.MAP_SAFE_MODE.get();
        mapSound = ClientConfig.MAP_SOUND.get();
        outlineColor = OutlineColor.parse(ClientConfig.OUTLINE_COLOR.get());
        outlineEnabled = ClientConfig.OUTLINE_ENABLED.get();
        outlineRgb = ClientConfig.OUTLINE_RGB.get();
    }

    public static boolean isGammaEnabled() {
        return gammaEnabled;
    }

    /** Persisted Gamma setting, additionally gated by the runtime module state. */
    public static boolean isGammaRuntimeEnabled() {
        return gammaEnabled && BuiltinModuleRuntime.isEnabled("htk:gamma");
    }

    public static double getGammaValue() {
        return gammaValue;
    }

    public static boolean isEnhancedGammaEnabled() {
        return enhancedGammaEnabled;
    }

    public static boolean isGammaLockEnabled() {
        return gammaLockEnabled;
    }

    public static boolean hasOriginalGammaCaptured() {
        return originalGammaCaptured;
    }

    public static double getOriginalGammaValue() {
        return originalGammaValue;
    }

    public static boolean isNoFogEnabled() { return noFogEnabled; }
    public static boolean isNoFogRuntimeEnabled() {
        return noFogEnabled && BuiltinModuleRuntime.isEnabled(com.heihun.toolkits.module.NoFogModule.ID);
    }
    public static void setNoFogEnabled(boolean enabled) {
        noFogEnabled = enabled;
        save();
    }

    public static boolean isNightVisionEnabled() {
        return nightVisionEnabled;
    }

    /** Persisted Night Vision setting, additionally gated by the runtime module state. */
    public static boolean isNightVisionRuntimeEnabled() {
        return nightVisionEnabled && BuiltinModuleRuntime.isEnabled("htk:night_vision");
    }

    public static boolean isMapSafeMode() { return mapSafeMode; }
    public static String getMapSound() { return mapSound; }
    public static void applyMapSettings(boolean safeMode, String sound) {
        if (!MapSound.valid(sound)) throw new IllegalArgumentException("无效的地图音效 ID");
        mapSound = sound;
        setMapSafeMode(safeMode);
    }

    public static boolean isOutlineEnabled() { return outlineEnabled; }
    public static boolean isOutlineRgb() { return outlineRgb; }
    public static int renderOutlineColor() {
        return outlineRgb ? OutlineColor.rainbow(outlineColor, System.nanoTime() / 1000000L) : outlineColor;
    }
    public static int getOutlineColor() { return outlineColor; }
    public static boolean useOutlineColor() {
        return outlineEnabled && BuiltinModuleRuntime.isEnabled(BlockOutlineModule.ID);
    }

    public static void setOutline(boolean enabled, int color) {
        outlineRgb = false;
        outlineColor = color;
        outlineEnabled = enabled;
        save();
    }

    public static void setMapSafeMode(boolean enabled) {
        mapSafeMode = enabled;
        save();
    }

    public static void setGamma(double value) {
        if (!GammaValues.isValid(value)) {
            throw new IllegalArgumentException("Gamma must be finite and between -500 and 500.");
        }
        gammaValue = value;
        gammaEnabled = true;
        save();
    }

    /** Apply a configuration-screen draft once; editing the value must not implicitly enable gamma. */
    public static void applySettings(boolean enabled, double value, boolean enhanced, boolean lock, boolean nightVision, boolean safeMode) {
        applySettings(enabled, value, enhanced, lock, nightVision, safeMode, outlineEnabled, outlineColor, outlineRgb, noFogEnabled);
    }

    public static void setOutlineEnabled(boolean enabled) {
        outlineEnabled = enabled;
        save();
    }

    public static void setOutlineRgb(boolean rgb) {
        outlineRgb = rgb;
        setOutlineEnabled(rgb || outlineEnabled);
    }

    public static void applySettings(boolean enabled, double value, boolean enhanced, boolean lock, boolean nightVision,
                                     boolean safeMode, boolean customOutline, int color, boolean rgb, boolean noFog) {
        if (!GammaValues.isValid(value)) {
            throw new IllegalArgumentException("Gamma must be finite and between -500 and 500.");
        }
        gammaEnabled = enabled;
        gammaValue = value;
        enhancedGammaEnabled = enhanced;
        gammaLockEnabled = lock;
        nightVisionEnabled = nightVision;
        noFogEnabled = noFog;
        mapSafeMode = safeMode;
        outlineColor = color;
        outlineEnabled = customOutline;
        outlineRgb = rgb;
        save();
    }

    public static void setGammaEnabled(boolean enabled) {
        gammaEnabled = enabled;
        save();
    }

    public static void toggleGamma() {
        setGammaEnabled(!gammaEnabled);
    }

    public static void setEnhancedGammaEnabled(boolean enabled) {
        enhancedGammaEnabled = enabled;
        save();
    }

    public static void toggleEnhancedGamma() {
        setEnhancedGammaEnabled(!enhancedGammaEnabled);
    }

    public static void setGammaLockEnabled(boolean enabled) {
        gammaLockEnabled = enabled;
        save();
    }

    public static void toggleGammaLock() {
        setGammaLockEnabled(!gammaLockEnabled);
    }

    public static void captureOriginalGamma(double value) {
        if (!GammaValues.isVanillaGamma(value)) {
            throw new IllegalArgumentException("Original gamma must be finite and between 0 and 1.");
        }
        originalGammaValue = value;
        originalGammaCaptured = true;
        save();
    }

    public static void clearOriginalGamma() {
        originalGammaCaptured = false;
        save();
    }

    public static void setNightVisionEnabled(boolean enabled) {
        nightVisionEnabled = enabled;
        save();
    }

    public static void toggleNightVision() {
        setNightVisionEnabled(!nightVisionEnabled);
    }

    private static void save() {
        ClientConfig.GAMMA_ENABLED.set(gammaEnabled);
        ClientConfig.GAMMA_VALUE.set(gammaValue);
        ClientConfig.ENHANCED_GAMMA_ENABLED.set(enhancedGammaEnabled);
        ClientConfig.GAMMA_LOCK_ENABLED.set(gammaLockEnabled);
        ClientConfig.ORIGINAL_GAMMA_CAPTURED.set(originalGammaCaptured);
        ClientConfig.ORIGINAL_GAMMA_VALUE.set(originalGammaValue);
        ClientConfig.NIGHT_VISION_ENABLED.set(nightVisionEnabled);
        ClientConfig.NO_FOG_ENABLED.set(noFogEnabled);
        ClientConfig.MAP_SAFE_MODE.set(mapSafeMode);
        ClientConfig.MAP_SOUND.set(mapSound);
        ClientConfig.OUTLINE_ENABLED.set(outlineEnabled);
        ClientConfig.OUTLINE_RGB.set(outlineRgb);
        ClientConfig.OUTLINE_COLOR.set(OutlineColor.format(outlineColor));
        ClientConfig.SPEC.save();
    }
}
