package com.heihun.toolkits.client;

/** A monotonic one-second timer used to rate-limit enhanced-gamma lock checks. */
public final class GammaLockTimer {
    public static final long CHECK_INTERVAL_NANOS = 1_000_000_000L;

    private long lastCheckNanos;
    private boolean started;

    public boolean isDue(long nowNanos, boolean enabled) {
        if (!enabled) {
            started = false;
            return false;
        }
        if (!started) {
            reset(nowNanos);
            return false;
        }
        if (nowNanos - lastCheckNanos < CHECK_INTERVAL_NANOS) {
            return false;
        }
        lastCheckNanos = nowNanos;
        return true;
    }

    public void reset(long nowNanos) {
        lastCheckNanos = nowNanos;
        started = true;
    }

    public void reset() {
        started = false;
    }
}
