package com.heihun.toolkits.config;

import com.heihun.toolkits.config.core.ReconnectSettings;
import com.heihun.toolkits.config.core.ReconnectTimer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReconnectTimerTest {
    private final ReconnectTimer<String> timer = new ReconnectTimer<>();

    @Test void failedAttemptsWaitAgainAndStopAtLimit() {
        var settings = new ReconnectSettings(true, 2, 5);
        timer.joined("A");
        assertNull(timer.tick(settings, true, false, 0));
        assertEquals(5, timer.secondsLeft(1));
        assertNull(timer.tick(settings, true, false, 4999));
        assertEquals("A", timer.tick(settings, true, false, 5000));
        assertNull(timer.tick(settings, false, true, 14000));
        assertNull(timer.tick(settings, true, false, 15000));
        assertEquals(2, timer.nextAttempt());
        assertEquals("A", timer.tick(settings, true, false, 20000));
        assertNull(timer.tick(settings, true, false, 21000));
        assertNull(timer.tick(settings, true, false, 30000));
        assertEquals(0, timer.secondsLeft(30000));
        timer.joined("B");
        assertNull(timer.tick(settings, true, false, 31000));
        assertEquals("B", timer.tick(settings, true, false, 36000));
    }

    @Test void unlimitedRetriesStopWhenLeavingTheDisconnectScreen() {
        var settings = new ReconnectSettings(true, -1, 1);
        timer.joined("A");
        for (int i = 0; i < 20; i++) {
            assertNull(timer.tick(settings, true, false, 2000L * i));
            assertEquals("A", timer.tick(settings, true, false, 2000L * i + 1000));
        }
        timer.tick(settings, true, false, 40000);
        timer.tick(settings, false, false, 40500);
        assertNull(timer.tick(settings, true, false, 41000));
        assertNull(timer.tick(settings, true, false, 51000));
    }

    @Test void disabledOrZeroAttemptsNeverStartCountdown() {
        for (var settings : new ReconnectSettings[]{ReconnectSettings.DEFAULT, new ReconnectSettings(true, 0, 1)}) {
            timer.joined("A");
            assertNull(timer.tick(settings, true, false, 0));
            assertEquals(0, timer.secondsLeft(0));
            assertNull(timer.tick(settings, true, false, 6000));
        }
    }
}
