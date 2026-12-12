package com.heihun.toolkits.compat.xaero;

import java.lang.ref.WeakReference;
import java.util.Objects;

/** Pairs completed clicks, not button-down events or drag frames. Java 8 compatible. */
public final class DoubleClickTracker {
    public static final long INTERVAL_NANOS = 300_000_000L;
    public static final double MAX_DISTANCE = 5.0D;
    private WeakReference<Object> screen = new WeakReference<>(null);
    private Object context;
    private long time;
    private double x;
    private double y;
    private boolean pending;

    public boolean click(Object currentScreen, Object currentContext, int button, double mouseX, double mouseY, long now) {
        if (currentScreen == null || button != 0 || !Double.isFinite(mouseX) || !Double.isFinite(mouseY)) {
            reset();
            return false;
        }
        double dx = mouseX - x;
        double dy = mouseY - y;
        long elapsed = now - time;
        if (pending && screen.get() == currentScreen && Objects.equals(context, currentContext)
                && elapsed >= 0 && elapsed <= INTERVAL_NANOS
                && dx * dx + dy * dy <= MAX_DISTANCE * MAX_DISTANCE) {
            reset(); // A triple click must not send two teleport requests.
            return true;
        }
        screen = new WeakReference<>(currentScreen);
        context = currentContext;
        time = now;
        x = mouseX;
        y = mouseY;
        pending = true;
        return false;
    }

    public void screenChanged(Object currentScreen) {
        if (pending && (currentScreen == null || screen.get() != currentScreen)) reset();
    }

    public void reset() {
        screen.clear();
        context = null;
        pending = false;
    }
}
