package com.heihun.toolkits.antiboom;

import java.util.Locale;
import java.util.logging.Logger;

/** AntiBoom mode semantics, adapted from MinesunshineOne's AntiBoom 1.0.4. */
public enum ProtectionMode {
    ALLOW(false, false), PROTECT(true, false), FIREWORK(true, true);

    private final boolean suppressBlocks, spawnFirework;
    ProtectionMode(boolean suppressBlocks, boolean spawnFirework) {
        this.suppressBlocks = suppressBlocks;
        this.spawnFirework = spawnFirework;
    }
    public boolean suppressBlocks() { return suppressBlocks; }
    public boolean spawnFirework() { return spawnFirework; }
    public static ProtectionMode parse(Object value, ProtectionMode fallback, Logger logger, String path) {
        if (value == null) return fallback;
        String text = String.valueOf(value).trim().toLowerCase(Locale.ROOT);
        if ("true".equals(text) || "protect".equals(text)) return PROTECT;
        if ("false".equals(text) || "allow".equals(text)) return ALLOW;
        if ("firework".equals(text)) return FIREWORK;
        logger.warning("Unknown protection mode '" + value + "' at " + path + ", falling back to " + fallback);
        return fallback;
    }
}
