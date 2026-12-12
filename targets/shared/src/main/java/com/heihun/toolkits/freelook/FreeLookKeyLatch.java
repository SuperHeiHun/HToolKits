package com.heihun.toolkits.freelook;

/** Consume queued clicks in every context, but only act once on an allowed rising edge. */
public final class FreeLookKeyLatch {
    private boolean wasDown;
    public boolean update(boolean down, boolean clicked, boolean allowed) {
        boolean result = allowed && clicked && !wasDown;
        wasDown = down;
        return result;
    }
}
