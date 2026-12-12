package com.heihun.toolkits.tabtps;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class RollingMetricsTest {
    @Test
    void tpsSamplesAreWeightedByElapsedTime() {
        RollingAverage average = new RollingAverage(2, false);
        assertEquals(-1, average.average());
        average.add(BigDecimal.valueOf(20), 1_000_000_000L);
        average.add(BigDecimal.valueOf(10), 2_000_000_000L);
        assertEquals(40.0D / 3, average.average(), 1e-10);
        average.add(BigDecimal.valueOf(5), 4_000_000_000L);
        assertEquals(40.0D / 6, average.average(), 1e-10);
    }

    @Test
    void primedWindowMatchesTabTpsDefaults() {
        assertEquals(20, new RollingAverage(5, true).average());
        assertThrows(IllegalArgumentException.class, () -> new RollingAverage(0, false));
        RollingAverage average = new RollingAverage(1, false);
        assertThrows(IllegalArgumentException.class, () -> average.add(BigDecimal.TEN, 0));
    }

    @Test
    void tickWindowExcludesUninitializedSlotsAndReplacesOldest() {
        TickTimes times = new TickTimes(2);
        assertEquals(-1, times.statistics().average);
        times.add(5_000_000);
        assertEquals(5, times.statistics().average);
        times.add(15_000_000);
        assertEquals(10, times.statistics().average);
        assertEquals(5, times.statistics().min);
        assertEquals(15, times.statistics().max);
        times.add(25_000_000);
        assertEquals(20, times.statistics().average);
        assertEquals(15, times.statistics().min);
    }

    @Test
    void serverMsptExcludesFiftyMillisecondTickSchedulingDelay() {
        ServerMetrics metrics = new ServerMetrics();
        int publications = 0;
        for (int i = 0; i <= 40; i++) {
            metrics.beginTick(i * 50_000_000L);
            if (metrics.endTick(i * 50_000_000L + 5_000_000L)) publications++;
        }
        MetricsSample sample = metrics.snapshot(2, 20);
        assertEquals(20, sample.tps(0), 1e-6);
        assertEquals(5, sample.tickTimes(0).average, 1e-6);
        assertEquals(2, publications);
    }

    @Test
    void endWithoutStartDoesNotPublish() {
        assertFalse(new ServerMetrics().endTick(Long.MAX_VALUE));
    }
}
