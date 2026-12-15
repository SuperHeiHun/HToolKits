package com.heihun.toolkits.client.config;

import com.heihun.toolkits.config.core.ConfigBackend;
import com.heihun.toolkits.config.core.ConfigDraft;
import com.heihun.toolkits.config.core.ConfigKeys;
import com.heihun.toolkits.config.core.HudPosition;
import com.heihun.toolkits.config.core.ConfigManager;
import com.heihun.toolkits.config.core.ConfigSnapshot;
import com.heihun.toolkits.tabtps.TpsSettings;

import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Consumer;

/** Detached editor model. No YACL/Minecraft classes, file writes, or live changes until apply(). */
public final class ClientConfigDraft {
    public boolean gammaEnabled;
    public double gammaValue;
    public boolean enhancedGamma;
    public boolean gammaLock;
    public boolean nightVision;
    public boolean noFog;
    public boolean hideWeather;
    public boolean reconnectEnabled;
    public int reconnectAttempts, reconnectDelay;
    public HudPosition fps = HudPosition.OFF, coords = HudPosition.OFF;
    public HudPosition kills = HudPosition.OFF, souls = HudPosition.OFF;
    public boolean mapSafeMode;
    public String mapSound = com.heihun.toolkits.config.core.MapSound.DEFAULT;

    static Map<String, java.util.List<String>> groupEffects(java.util.List<String> ids) {
        Map<String, java.util.List<String>> groups = new LinkedHashMap<>();
        for (String id : ids) {
            String namespace = id.substring(0, id.indexOf(':'));
            groups.computeIfAbsent(namespace, key -> new java.util.ArrayList<>()).add(id);
        }
        return groups;
    }
    public boolean outlineEnabled;
    public boolean outlineRgb;
    public int outlineColor;
    private final Properties tabTps;
    private final VisualSettings originalVisuals;

    public ClientConfigDraft(VisualSettings visuals, TpsSettings settings) {
        originalVisuals = visuals;
        gammaEnabled = visuals.gammaEnabled();
        gammaValue = visuals.gammaValue();
        enhancedGamma = visuals.enhancedGamma();
        gammaLock = visuals.gammaLock();
        nightVision = visuals.nightVision();
        noFog = visuals.noFog();
        mapSafeMode = visuals.mapSafeMode();
        outlineEnabled = visuals.outlineEnabled();
        outlineRgb = visuals.outlineRgb();
        outlineColor = visuals.outlineColor();
        tabTps = settings.snapshot();
    }

    public boolean enabled(String key) {
        String value = tabTps.getProperty(key, "source.enabled".equals(key) ? "true" : "false");
        return "source.enabled".equals(key) ? !"false".equalsIgnoreCase(value.trim()) : Boolean.parseBoolean(value);
    }

    public void setEnabled(String key, boolean enabled) { tabTps.setProperty(key, Boolean.toString(enabled)); }
    public String text(String key) { return tabTps.getProperty(key, ""); }

    public void setText(String key, String value) {
        // Keep the HUD's existing separator limit rather than writing an unusable UI value.
        tabTps.setProperty(key, "separator".equals(key) && value.length() > 64 ? value.substring(0, 64) : value);
    }

    public TextColor color(String key) {
        String value = text(key).toLowerCase(Locale.ROOT);
        for (TextColor color : TextColor.values()) if (value.equals(String.valueOf(color.code))) return color;
        return TextColor.GRAY;
    }

    public void setColor(String key, TextColor value) { setText(key, String.valueOf(value.code)); }

    public BossFill bossFill() {
        String mode = text("bossbar.fill").toUpperCase(Locale.ROOT);
        boolean mspt = mode.contains("MSPT");
        return mode.startsWith("REVERSE_") ? (mspt ? BossFill.REVERSE_MSPT : BossFill.REVERSE_TPS) : (mspt ? BossFill.MSPT : BossFill.TPS);
    }

    public void setBossFill(BossFill value) { setText("bossbar.fill", value.name()); }

    public void apply(Consumer<VisualSettings> saveVisuals, TpsSettings settings) {
        if (saveVisuals == null || settings == null) throw new IllegalArgumentException("Config save handlers are required");
        ConfigBackend backend = new ConfigBackend() {
            @Override public Map<String, ?> read() {
                Map<String, Object> values = new LinkedHashMap<String, Object>();
                values.put(ConfigKeys.GAMMA_ENABLED.id(), gammaEnabled);
                values.put(ConfigKeys.GAMMA_VALUE.id(), gammaValue);
                values.put(ConfigKeys.GAMMA_ENHANCED.id(), enhancedGamma);
                values.put(ConfigKeys.GAMMA_LOCK.id(), gammaLock);
                values.put(ConfigKeys.NIGHT_VISION.id(), nightVision);
                values.put(ConfigKeys.NO_FOG.id(), noFog);
                values.put(ConfigKeys.MAP_SAFE_MODE.id(), mapSafeMode);
                values.put(ConfigKeys.OUTLINE_ENABLED.id(), outlineEnabled);
                values.put(ConfigKeys.OUTLINE_RGB.id(), outlineRgb);
                values.put(ConfigKeys.OUTLINE_COLOR.id(), outlineColor);
                values.put(ConfigKeys.TAB_TPS_TAB.id(), enabled("tab.enabled"));
                values.put(ConfigKeys.TAB_TPS_BOSSBAR.id(), enabled("bossbar.enabled"));
                values.put(ConfigKeys.TAB_TPS_ACTIONBAR.id(), enabled("actionbar.enabled"));
                values.put(ConfigKeys.TAB_TPS_SOURCE.id(), enabled("source.enabled"));
                return values;
            }

            @Override public void write(ConfigSnapshot snapshot) throws java.io.IOException {
                VisualSettings nextVisuals = new VisualSettings(snapshot.get(ConfigKeys.GAMMA_ENABLED),
                        snapshot.get(ConfigKeys.GAMMA_VALUE), snapshot.get(ConfigKeys.GAMMA_ENHANCED),
                        snapshot.get(ConfigKeys.GAMMA_LOCK), snapshot.get(ConfigKeys.NIGHT_VISION),
                        snapshot.get(ConfigKeys.MAP_SAFE_MODE), snapshot.get(ConfigKeys.OUTLINE_ENABLED),
                        snapshot.get(ConfigKeys.OUTLINE_COLOR), snapshot.get(ConfigKeys.OUTLINE_RGB), snapshot.get(ConfigKeys.NO_FOG));
                Properties savedTabTps = new Properties();
                savedTabTps.putAll(tabTps);
                savedTabTps.setProperty("tab.enabled", Boolean.toString(snapshot.get(ConfigKeys.TAB_TPS_TAB)));
                savedTabTps.setProperty("bossbar.enabled", Boolean.toString(snapshot.get(ConfigKeys.TAB_TPS_BOSSBAR)));
                savedTabTps.setProperty("actionbar.enabled", Boolean.toString(snapshot.get(ConfigKeys.TAB_TPS_ACTIONBAR)));
                savedTabTps.setProperty("source.enabled", Boolean.toString(snapshot.get(ConfigKeys.TAB_TPS_SOURCE)));
                try {
                    // Apply the first backend, then persist the second. If the second
                    // backend fails, restore the first backend before surfacing the error.
                    saveVisuals.accept(nextVisuals);
                    settings.applyChecked(savedTabTps);
                } catch (RuntimeException error) {
                    rollbackVisuals(saveVisuals, error);
                    throw error;
                } catch (java.io.IOException error) {
                    rollbackVisuals(saveVisuals, error);
                    throw error;
                }
            }

            private void rollbackVisuals(Consumer<VisualSettings> save, Throwable original) {
                try { save.accept(originalVisuals); }
                catch (RuntimeException rollback) { original.addSuppressed(rollback); }
            }
        };
        try {
            ConfigManager manager = new ConfigManager(ConfigKeys.editorSchema(), backend);
            manager.load();
            ConfigDraft transaction = manager.draft();
            transaction.set(ConfigKeys.GAMMA_ENABLED, gammaEnabled);
            transaction.set(ConfigKeys.GAMMA_VALUE, gammaValue);
            transaction.set(ConfigKeys.GAMMA_ENHANCED, enhancedGamma);
            transaction.set(ConfigKeys.GAMMA_LOCK, gammaLock);
            transaction.set(ConfigKeys.NIGHT_VISION, nightVision);
            transaction.set(ConfigKeys.NO_FOG, noFog);
            transaction.set(ConfigKeys.MAP_SAFE_MODE, mapSafeMode);
            transaction.set(ConfigKeys.OUTLINE_ENABLED, outlineEnabled);
            transaction.set(ConfigKeys.OUTLINE_RGB, outlineRgb);
            transaction.set(ConfigKeys.OUTLINE_COLOR, outlineColor);
            transaction.set(ConfigKeys.TAB_TPS_TAB, enabled("tab.enabled"));
            transaction.set(ConfigKeys.TAB_TPS_BOSSBAR, enabled("bossbar.enabled"));
            transaction.set(ConfigKeys.TAB_TPS_ACTIONBAR, enabled("actionbar.enabled"));
            transaction.set(ConfigKeys.TAB_TPS_SOURCE, enabled("source.enabled"));
            manager.commit(transaction);
        } catch (RuntimeException error) {
            throw error;
        } catch (Exception error) {
            throw new IllegalStateException("Could not commit client configuration", error);
        }
    }

    public record VisualSettings(boolean gammaEnabled, double gammaValue, boolean enhancedGamma, boolean gammaLock,
                                 boolean nightVision, boolean mapSafeMode, boolean outlineEnabled, int outlineColor, boolean outlineRgb, boolean noFog) {
        public VisualSettings(boolean gammaEnabled, double gammaValue, boolean enhancedGamma, boolean gammaLock,
                              boolean nightVision, boolean mapSafeMode) {
            this(gammaEnabled, gammaValue, enhancedGamma, gammaLock, nightVision, mapSafeMode, false,
                    com.heihun.toolkits.config.core.OutlineColor.DEFAULT, false, false);
        }
    }
    public enum BossFill { MSPT, TPS, REVERSE_MSPT, REVERSE_TPS }
    public enum TextColor {
        BLACK('0'), DARK_BLUE('1'), DARK_GREEN('2'), DARK_AQUA('3'), DARK_RED('4'), DARK_PURPLE('5'), GOLD('6'), GRAY('7'),
        DARK_GRAY('8'), BLUE('9'), GREEN('a'), AQUA('b'), RED('c'), LIGHT_PURPLE('d'), YELLOW('e'), WHITE('f');
        public final char code;
        TextColor(char code) { this.code = code; }
    }
}
