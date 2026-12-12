package com.heihun.toolkits.client.config;

import com.heihun.toolkits.client.GammaValues;
import com.heihun.toolkits.tabtps.TpsSettings;

import java.util.Locale;
import java.util.Properties;
import java.util.function.Consumer;

/** Detached editor model. No YACL/Minecraft classes, file writes, or live changes until apply(). */
public final class ClientConfigDraft {
    public boolean gammaEnabled;
    public double gammaValue;
    public boolean enhancedGamma;
    public boolean gammaLock;
    public boolean nightVision;
    public boolean mapSafeMode;
    private final Properties tabTps;

    public ClientConfigDraft(VisualSettings visuals, TpsSettings settings) {
        gammaEnabled = visuals.gammaEnabled();
        gammaValue = visuals.gammaValue();
        enhancedGamma = visuals.enhancedGamma();
        gammaLock = visuals.gammaLock();
        nightVision = visuals.nightVision();
        mapSafeMode = visuals.mapSafeMode();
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
        if (!GammaValues.isValid(gammaValue)) throw new IllegalArgumentException("Gamma must be finite and between -500 and 500.");
        saveVisuals.accept(new VisualSettings(gammaEnabled, gammaValue, enhancedGamma, gammaLock, nightVision, mapSafeMode));
        settings.apply(tabTps);
    }

    public record VisualSettings(boolean gammaEnabled, double gammaValue, boolean enhancedGamma, boolean gammaLock,
                                 boolean nightVision, boolean mapSafeMode) { }
    public enum BossFill { MSPT, TPS, REVERSE_MSPT, REVERSE_TPS }
    public enum TextColor {
        BLACK('0'), DARK_BLUE('1'), DARK_GREEN('2'), DARK_AQUA('3'), DARK_RED('4'), DARK_PURPLE('5'), GOLD('6'), GRAY('7'),
        DARK_GRAY('8'), BLUE('9'), GREEN('a'), AQUA('b'), RED('c'), LIGHT_PURPLE('d'), YELLOW('e'), WHITE('f');
        public final char code;
        TextColor(char code) { this.code = code; }
    }
}
