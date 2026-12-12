/*
 * Adapted from TabTPS by Jason Penilla, Copyright (c) 2020-2024.
 * Licensed under MIT; see licenses/TabTPS-MIT.txt.
 * Based on Paper's MIT-licensed tick loop implementation by Daniel Ennis/Aikar.
 */
package com.heihun.toolkits.tabtps;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;

/** Time-weighted samples, rather than an unweighted average of TPS values. */
public final class RollingAverage {
    private final BigDecimal[] samples;
    private final long[] times;
    private BigDecimal total = BigDecimal.ZERO;
    private long time;
    private int index;

    public RollingAverage(int size, boolean primeWithTwentyTps) {
        if (size <= 0) throw new IllegalArgumentException("Window must be positive.");
        samples = new BigDecimal[size];
        times = new long[size];
        Arrays.fill(samples, BigDecimal.ZERO);
        if (primeWithTwentyTps) {
            Arrays.fill(samples, BigDecimal.valueOf(20));
            Arrays.fill(times, 1_000_000_000L);
            time = size * 1_000_000_000L;
            total = BigDecimal.valueOf(20).multiply(BigDecimal.valueOf(time));
        }
    }

    public void add(BigDecimal value, long durationNanos) {
        if (durationNanos <= 0 || value.signum() < 0) throw new IllegalArgumentException("Invalid sample.");
        time -= times[index];
        total = total.subtract(samples[index].multiply(BigDecimal.valueOf(times[index])));
        samples[index] = value;
        times[index] = durationNanos;
        time += durationNanos;
        total = total.add(value.multiply(BigDecimal.valueOf(durationNanos)));
        index = (index + 1) % samples.length;
    }

    public double average() {
        return time == 0 ? -1.0D : total.divide(BigDecimal.valueOf(time), 30, RoundingMode.HALF_UP).doubleValue();
    }
}
