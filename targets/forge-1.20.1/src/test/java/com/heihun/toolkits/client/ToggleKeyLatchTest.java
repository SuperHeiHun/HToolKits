package com.heihun.toolkits.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ToggleKeyLatchTest {
    @Test
    void holdingAKeyTogglesOnlyOnce() {
        ToggleKeyLatch latch = new ToggleKeyLatch();
        assertTrue(latch.update(true, true, true));
        assertFalse(latch.update(true, true, true));
        assertFalse(latch.update(true, false, true));
        assertFalse(latch.update(false, false, true));
        assertTrue(latch.update(true, true, true));
    }

    @Test
    void quickPressAndReleaseBetweenTicksStillToggles() {
        ToggleKeyLatch latch = new ToggleKeyLatch();
        assertTrue(latch.update(false, true, true));
        assertFalse(latch.update(false, false, true));
    }

    @Test
    void menuOrChatClicksDoNotCarryIntoGameplay() {
        ToggleKeyLatch latch = new ToggleKeyLatch();
        assertFalse(latch.update(true, true, false));
        assertFalse(latch.update(true, true, true));
        assertFalse(latch.update(false, false, true));
        assertTrue(latch.update(true, true, true));
    }

    @Test
    void unfocusedWindowDoesNotToggle() {
        ToggleKeyLatch latch = new ToggleKeyLatch();
        assertFalse(latch.update(false, true, false));
        assertFalse(latch.update(false, false, true));
    }

    @Test
    void separateKeysHaveIndependentLatches() {
        ToggleKeyLatch gamma = new ToggleKeyLatch();
        ToggleKeyLatch nightVision = new ToggleKeyLatch();
        assertTrue(gamma.update(true, true, true));
        assertTrue(nightVision.update(true, true, true));
        assertFalse(gamma.update(true, true, true));
        assertFalse(nightVision.update(true, true, true));
    }
}
