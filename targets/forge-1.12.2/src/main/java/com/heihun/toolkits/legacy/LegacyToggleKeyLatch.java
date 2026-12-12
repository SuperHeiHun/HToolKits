package com.heihun.toolkits.legacy;

final class LegacyToggleKeyLatch {
    private boolean wasDown;

    boolean update(boolean down, boolean clicked, boolean allowed) {
        boolean toggle = allowed && clicked && !wasDown;
        wasDown = down;
        return toggle;
    }
}
