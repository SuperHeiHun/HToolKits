package com.heihun.toolkits.antiboom;

import java.util.Locale;
import java.util.Objects;

/** Inclusive block-coordinate cuboid; first matching configured rule wins. */
public final class RegionProtectionRule {
    public final String world;
    public final int minX, minY, minZ, maxX, maxY, maxZ;
    public final ProtectionMode mode;
    public RegionProtectionRule(String world, int x1, int y1, int z1, int x2, int y2, int z2, ProtectionMode mode) {
        this.world = Objects.requireNonNull(world).trim().toLowerCase(Locale.ROOT);
        this.mode = Objects.requireNonNull(mode);
        minX = Math.min(x1, x2); minY = Math.min(y1, y2); minZ = Math.min(z1, z2);
        maxX = Math.max(x1, x2); maxY = Math.max(y1, y2); maxZ = Math.max(z1, z2);
    }
    public boolean contains(int x, int y, int z) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }
}
