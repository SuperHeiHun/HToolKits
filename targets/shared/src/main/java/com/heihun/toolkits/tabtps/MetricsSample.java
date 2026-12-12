package com.heihun.toolkits.tabtps;

/** Immutable, Java-8-compatible telemetry shared by all three loaders. -1 means unavailable. */
public final class MetricsSample {
    public static final TickStats UNKNOWN_STATS = TickStats.UNKNOWN;
    private final double[] tps;
    private final TickStats[] tickTimes;
    public final long heapUsed;
    public final long heapCommitted;
    public final long heapMax;
    public final double cpuPercent;
    public final int players;
    public final int maxPlayers;

    public MetricsSample(double[] tps, TickStats[] tickTimes, long used, long committed, long max,
                         double cpuPercent, int players, int maxPlayers) {
        if (tps.length != 4 || tickTimes.length != 3) throw new IllegalArgumentException("Invalid window count.");
        for (double value : tps) TickStats.requireMetric(value);
        for (TickStats stats : tickTimes) if (stats == null) throw new IllegalArgumentException("Missing stats.");
        if (used < -1 || committed < -1 || max < -1 || players < 0 || maxPlayers < 0
                || !Double.isFinite(cpuPercent) || cpuPercent < -1 || cpuPercent > 100) {
            throw new IllegalArgumentException("Invalid telemetry.");
        }
        this.tps = tps.clone();
        this.tickTimes = tickTimes.clone();
        heapUsed = used;
        heapCommitted = committed;
        heapMax = max;
        this.cpuPercent = cpuPercent;
        this.players = players;
        this.maxPlayers = maxPlayers;
    }

    public double tps(int window) { return tps[window]; }
    public TickStats tickTimes(int window) { return tickTimes[window]; }

    public MetricsSample withoutPrivateMetrics(boolean memory, boolean cpu) {
        return new MetricsSample(tps, tickTimes, memory ? heapUsed : -1, memory ? heapCommitted : -1,
                memory ? heapMax : -1, cpu ? cpuPercent : -1, players, maxPlayers);
    }

    public static MetricsSample estimated(double[] tps, int players) {
        return new MetricsSample(tps, new TickStats[]{UNKNOWN_STATS, UNKNOWN_STATS, UNKNOWN_STATS},
                -1, -1, -1, -1, Math.max(0, players), 0);
    }

    public static final class TickStats {
        public static final TickStats UNKNOWN = new TickStats(-1, -1, -1);
        public final double average;
        public final double min;
        public final double max;

        public TickStats(double average, double min, double max) {
            requireMetric(average);
            requireMetric(min);
            requireMetric(max);
            if ((average == -1 || min == -1 || max == -1) && !(average == -1 && min == -1 && max == -1)) {
                throw new IllegalArgumentException("Partial tick statistics.");
            }
            if (average != -1 && (min > average || average > max)) throw new IllegalArgumentException("Unordered stats.");
            this.average = average;
            this.min = min;
            this.max = max;
        }

        // Keep validation here: calling an outer static method while UNKNOWN is being created
        // would initialize MetricsSample and capture the still-null UNKNOWN in UNKNOWN_STATS.
        private static void requireMetric(double value) {
            if (!Double.isFinite(value) || (value < 0 && value != -1)) throw new IllegalArgumentException("Invalid metric.");
        }
    }
}
