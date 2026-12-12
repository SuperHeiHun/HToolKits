/*
 * Adapted from TabTPS by Jason Penilla, Copyright (c) 2020-2024.
 * Licensed under MIT; see licenses/TabTPS-MIT.txt.
 * Based on Paper's MIT-licensed tick times API by William Blake Galbreath/BillyGalbreath.
 */
package com.heihun.toolkits.tabtps;

public final class TickTimes {
    private final long[] times;
    private int index;

    public TickTimes(int length) {
        if (length <= 0) throw new IllegalArgumentException("Window must be positive.");
        times = new long[length];
    }

    public void add(long nanos) {
        if (nanos < 0) throw new IllegalArgumentException("Negative tick time.");
        times[index] = Math.max(1L, nanos);
        index = (index + 1) % times.length;
    }

    public MetricsSample.TickStats statistics() {
        long min = Long.MAX_VALUE;
        long max = 0;
        double total = 0;
        int count = 0;
        for (long nanos : times) {
            if (nanos == 0) continue;
            min = Math.min(min, nanos);
            max = Math.max(max, nanos);
            total += nanos;
            count++;
        }
        return count == 0 ? MetricsSample.TickStats.UNKNOWN
                : new MetricsSample.TickStats(total / count / 1_000_000.0D, min / 1_000_000.0D, max / 1_000_000.0D);
    }
}
