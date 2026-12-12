package com.heihun.toolkits.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GammaLockTimerTest {
    @Test
    void checksNoMoreOftenThanOncePerSecond() {
        GammaLockTimer timer = new GammaLockTimer();

        assertFalse(timer.isDue(100L, true));
        assertFalse(timer.isDue(100L + GammaLockTimer.CHECK_INTERVAL_NANOS - 1L, true));
        assertTrue(timer.isDue(100L + GammaLockTimer.CHECK_INTERVAL_NANOS, true));
        assertFalse(timer.isDue(100L + GammaLockTimer.CHECK_INTERVAL_NANOS, true));
        assertTrue(timer.isDue(100L + 2L * GammaLockTimer.CHECK_INTERVAL_NANOS, true));
    }

    @Test
    void disablingLockStartsANewIntervalWhenReenabled() {
        GammaLockTimer timer = new GammaLockTimer();
        assertFalse(timer.isDue(0L, true));
        assertFalse(timer.isDue(GammaLockTimer.CHECK_INTERVAL_NANOS, false));
        assertFalse(timer.isDue(2L * GammaLockTimer.CHECK_INTERVAL_NANOS, true));
        assertTrue(timer.isDue(3L * GammaLockTimer.CHECK_INTERVAL_NANOS, true));
    }
}
