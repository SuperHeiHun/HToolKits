package com.heihun.toolkits.config.core;

import java.util.Locale;

/** 命令和文件使用 RRGGBB 或 RRGGBBAA，内部使用与选色器相同的 ARGB。 */
public final class OutlineColor {
    public static final int DEFAULT = 0xFF00FFFF;

    private OutlineColor() {}

    /** 六秒一圈，仅替换 RGB，保留选色器设置的不透明度。 */
    public static int rainbow(int color, long millis) {
        float hue = Math.floorMod(millis, 6000L) / 6000F;
        return (color & 0xFF000000) | (java.awt.Color.HSBtoRGB(hue, 1F, 1F) & 0xFFFFFF);
    }

    public static boolean valid(Object value) {
        return value instanceof String && ((String) value).matches("#?[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?");
    }

    public static int parse(String value) {
        if (!valid(value)) throw new IllegalArgumentException("请使用 RRGGBB 或 RRGGBBAA，例如 00FFFF80");
        String hex = value.startsWith("#") ? value.substring(1) : value;
        int rgba = Integer.parseUnsignedInt(hex, 16);
        return hex.length() == 6 ? rgba | 0xFF000000 : Integer.rotateRight(rgba, 8);
    }

    public static String format(int argb) {
        return String.format(Locale.ROOT, "%08X", Integer.rotateLeft(argb, 8));
    }

    public static float red(int color) { return ((color >>> 16) & 255) / 255F; }
    public static float green(int color) { return ((color >>> 8) & 255) / 255F; }
    public static float blue(int color) { return (color & 255) / 255F; }
    public static float alpha(int color) { return (color >>> 24) / 255F; }
}
