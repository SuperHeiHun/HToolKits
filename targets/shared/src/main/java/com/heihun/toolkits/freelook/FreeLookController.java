package com.heihun.toolkits.freelook;

/** Java 8 camera-only state, adapted from the user-supplied FreeLook project. Never holds an entity API. */
public final class FreeLookController {
    private boolean active;
    private Object world;
    private Object player;
    private int previousPerspective;
    private float yaw;
    private float pitch;

    public boolean active() { return active; }
    public float yaw() { return yaw; }
    public float pitch() { return pitch; }
    public int previousPerspective() { return previousPerspective; }

    public boolean begin(Object world, Object player, int perspective, float yaw, float pitch) {
        if (active || world == null || player == null || perspective < 0 || perspective > 2
                || !Float.isFinite(yaw) || !Float.isFinite(pitch)) return false;
        this.world = world; this.player = player; previousPerspective = perspective;
        this.yaw = wrap(yaw); this.pitch = clamp(pitch);
        active = true;
        return true;
    }

    public boolean valid(Object world, Object player, boolean eligible) {
        return active && eligible && this.world == world && this.player == player;
    }

    public void end() {
        active = false; world = null; player = null;
    }

    /** Incoming deltas already include vanilla sensitivity, inversion and smooth-camera processing. */
    public void turn(double deltaYaw, double deltaPitch, double multiplier) {
        if (!active || !Double.isFinite(deltaYaw) || !Double.isFinite(deltaPitch)
                || !Double.isFinite(multiplier) || multiplier <= 0) return;
        double nextYaw = yaw + deltaYaw * 0.15D * multiplier;
        double nextPitch = pitch + deltaPitch * 0.15D * multiplier;
        if (!Double.isFinite(nextYaw) || !Double.isFinite(nextPitch)) return;
        yaw = wrap(nextYaw); pitch = (float) Math.max(-90D, Math.min(90D, nextPitch));
    }

    /** Offset from the interpolated player eye, looking back along the independent camera direction. */
    public Offset offset(double distance) {
        double y = Math.toRadians(yaw), p = Math.toRadians(pitch);
        return new Offset(Math.sin(y) * Math.cos(p) * distance,
                Math.sin(p) * distance, -Math.cos(y) * Math.cos(p) * distance);
    }

    private static float wrap(double angle) {
        double wrapped = angle % 360D;
        return (float) (wrapped >= 180D ? wrapped - 360D : wrapped < -180D ? wrapped + 360D : wrapped);
    }
    private static float clamp(float angle) { return Math.max(-90F, Math.min(90F, angle)); }

    public static final class Offset {
        public final double x, y, z;
        private Offset(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
    }
}
