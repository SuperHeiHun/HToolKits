package com.heihun.toolkits.client;

public final class GammaValues {
    public static final double DEFAULT_GAMMA = 10.0D;
    public static final double MIN_GAMMA = -500.0D;
    public static final double MAX_GAMMA = 500.0D;

    private GammaValues() {}

    public static boolean isValid(double value) {
        return Double.isFinite(value) && value >= MIN_GAMMA && value <= MAX_GAMMA;
    }

    public static boolean isVanillaGamma(double value) {
        return Double.isFinite(value) && value >= 0.0D && value <= 1.0D;
    }

    public static double forRendering(double value) {
        if (!isValid(value)) {
            return DEFAULT_GAMMA;
        }
        // LightTexture converts the Double to a float. Keep this defensive check for future changes.
        return Math.max((double) -Float.MAX_VALUE, Math.min(value, (double) Float.MAX_VALUE));
    }
}
