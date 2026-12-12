package com.heihun.toolkits.client;

public final class ToggleKeyLatch {
    private boolean wasDown;

    public boolean update(boolean down, boolean clicked, boolean allowed) {
        boolean toggle = allowed && clicked && !wasDown;
        wasDown = down;
        return toggle;
    }
}
