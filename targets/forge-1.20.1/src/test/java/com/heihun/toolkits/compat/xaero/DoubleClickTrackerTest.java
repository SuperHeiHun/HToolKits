package com.heihun.toolkits.compat.xaero;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoubleClickTrackerTest {
    private final DoubleClickTracker tracker = new DoubleClickTracker();
    private final Object screen = new Object();

    @Test
    void twoNearbyCompletedLeftClicksTriggerOnce() {
        assertFalse(click(0, 100, 100, 0));
        assertTrue(click(0, 103, 104, DoubleClickTracker.INTERVAL_NANOS));
        assertFalse(click(0, 103, 104, DoubleClickTracker.INTERVAL_NANOS + 1));
    }

    @Test
    void slowOrDistantClicksStartANewPair() {
        assertFalse(click(0, 0, 0, 0));
        assertFalse(click(0, 0, 0, DoubleClickTracker.INTERVAL_NANOS + 1));
        assertFalse(click(0, 6, 0, DoubleClickTracker.INTERVAL_NANOS + 2));
        assertTrue(click(0, 6, 0, DoubleClickTracker.INTERVAL_NANOS + 3));
    }

    @Test
    void rightAndMiddleButtonsResetThePair() {
        for (int button : new int[]{1, 2}) {
            assertFalse(click(0, 10, 10, 0));
            assertFalse(click(button, 10, 10, 1));
            assertFalse(click(0, 10, 10, 2));
            tracker.reset();
        }
    }

    @Test
    void screenAndViewContextCannotCarryClicksAcrossMaps() {
        assertFalse(tracker.click(screen, "overworld", 0, 10, 10, 0));
        assertFalse(tracker.click(new Object(), "overworld", 0, 10, 10, 1));
        assertFalse(tracker.click(screen, "nether", 0, 10, 10, 2));
        assertFalse(tracker.click(screen, "overworld", 0, 10, 10, 3));
    }

    @Test
    void closingOrReplacingTheScreenClearsPendingClicks() {
        assertFalse(click(0, 10, 10, 0));
        tracker.screenChanged(null);
        assertFalse(click(0, 10, 10, 1));
        tracker.screenChanged(new Object());
        assertFalse(click(0, 10, 10, 2));
        tracker.screenChanged(screen);
        assertTrue(click(0, 10, 10, 3));
    }

    @Test
    void invalidCoordinatesAndBackwardsTimeDoNotTrigger() {
        assertFalse(click(0, 10, 10, 10));
        assertFalse(click(0, 10, 10, 9));
        assertFalse(click(0, Double.NaN, 10, 10));
        assertFalse(click(0, 10, Double.POSITIVE_INFINITY, 11));
        assertFalse(tracker.click(null, "map", 0, 10, 10, 12));
        assertFalse(click(0, 10, 10, 13));
    }

    private boolean click(int button, double x, double y, long time) {
        return tracker.click(screen, "map", button, x, y, time);
    }
}
