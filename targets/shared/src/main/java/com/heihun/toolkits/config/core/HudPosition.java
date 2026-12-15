package com.heihun.toolkits.config.core;

import java.util.Locale;

/** 按缩放后的 GUI 尺寸定位，同角时第二行向屏幕内侧排列。 */
public enum HudPosition {
    OFF, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT;

    public static HudPosition parse(String value) {
        return valueOf(value.toUpperCase(Locale.ROOT));
    }

    public static HudPosition load(String value) {
        try { return parse(value); }
        catch (IllegalArgumentException invalid) { return OFF; }
    }

    public int x(int width, int textWidth) {
        return this == TOP_RIGHT || this == BOTTOM_RIGHT ? Math.max(0, width - textWidth - 5) : 5;
    }

    public int y(int height, int lineHeight, boolean second) {
        return y(height, lineHeight, second ? 1 : 0);
    }

    public int y(int height, int lineHeight, int row) {
        int inset = 5 + row * (lineHeight + 3);
        return this == BOTTOM_LEFT || this == BOTTOM_RIGHT ? height - lineHeight - inset : inset;
    }

    /** 每帧只为实际绘制的行分配位置。 */
    public static final class Rows {
        private final int[] rows = new int[HudPosition.values().length];
        public int next(HudPosition corner) { return rows[corner.ordinal()]++; }
    }

    public static String coordinates(double x, double y, double z) {
        return "X: " + (int) Math.floor(x) + "  Y: " + (int) Math.floor(y) + "  Z: " + (int) Math.floor(z);
    }
}
