package com.heihun.toolkits.tabtps;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MetricsSampleTest {
    @Test
    void sampleStillRejectsInvalidRatesAndMissingStatistics() {
        for (double invalid : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, -2, -0.5D}) {
            assertThrows(IllegalArgumentException.class, () -> MetricsSample.estimated(new double[]{invalid, 20, 20, 20}, 1));
        }
        IllegalArgumentException missing = assertThrows(IllegalArgumentException.class,
                () -> new MetricsSample(new double[]{20, 20, 20, 20},
                        new MetricsSample.TickStats[]{MetricsSample.UNKNOWN_STATS, null, MetricsSample.UNKNOWN_STATS},
                        -1, -1, -1, -1, 1, 20));
        assertEquals("Missing stats.", missing.getMessage());
    }

    @Test
    void tickStatisticsStillRejectInvalidPartialAndUnorderedMetrics() {
        for (double invalid : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, -2, -0.5D}) {
            assertThrows(IllegalArgumentException.class, () -> new MetricsSample.TickStats(invalid, 1, 10));
            assertThrows(IllegalArgumentException.class, () -> new MetricsSample.TickStats(5, invalid, 10));
            assertThrows(IllegalArgumentException.class, () -> new MetricsSample.TickStats(5, 1, invalid));
        }
        assertThrows(IllegalArgumentException.class, () -> new MetricsSample.TickStats(-1, 1, 10));
        assertThrows(IllegalArgumentException.class, () -> new MetricsSample.TickStats(5, -1, 10));
        assertThrows(IllegalArgumentException.class, () -> new MetricsSample.TickStats(5, 1, -1));
        assertThrows(IllegalArgumentException.class, () -> new MetricsSample.TickStats(5, 6, 10));
        assertThrows(IllegalArgumentException.class, () -> new MetricsSample.TickStats(5, 1, 4));
        MetricsSample.TickStats unknown = new MetricsSample.TickStats(-1, -1, -1);
        assertEquals(-1, unknown.average);
        assertEquals(-1, unknown.min);
        assertEquals(-1, unknown.max);
    }
}
