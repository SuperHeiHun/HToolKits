package com.heihun.toolkits.tabtps;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Server-thread collector. Tick durations exclude the sleep between server ticks. */
public final class ServerMetrics {
    private final TickTimes[] ticks = {new TickTimes(100), new TickTimes(200), new TickTimes(1200)};
    private final RollingAverage[] tps = {new RollingAverage(5, true), new RollingAverage(60, true),
            new RollingAverage(300, true), new RollingAverage(900, true)};
    private long tickStart;
    private long sampleStart;
    private long lastPublish;
    private int sampleTicks;
    private boolean started;
    private boolean inTick;

    public void beginTick(long now) {
        if (!started) {
            started = true;
            sampleStart = now;
            lastPublish = now;
        } else if (++sampleTicks == 20) {
            long duration = now - sampleStart;
            if (duration > 0) {
                BigDecimal rate = BigDecimal.valueOf(20_000_000_000L).divide(BigDecimal.valueOf(duration), 30, RoundingMode.HALF_UP);
                for (RollingAverage window : tps) window.add(rate, duration);
            }
            sampleTicks = 0;
            sampleStart = now;
        }
        tickStart = now;
        inTick = true;
    }

    public boolean endTick(long now) {
        if (!inTick) return false;
        inTick = false;
        for (TickTimes window : ticks) window.add(Math.max(0, now - tickStart));
        if (now - lastPublish < 1_000_000_000L) return false;
        lastPublish = now;
        return true;
    }

    public MetricsSample snapshot(int players, int maxPlayers) {
        MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        double cpu = -1;
        java.lang.management.OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
        if (os instanceof com.sun.management.OperatingSystemMXBean) {
            double load = ((com.sun.management.OperatingSystemMXBean) os).getProcessCpuLoad();
            if (Double.isFinite(load) && load >= 0) cpu = Math.min(100, load * 100);
        }
        return new MetricsSample(new double[]{tps[0].average(), tps[1].average(), tps[2].average(), tps[3].average()},
                new MetricsSample.TickStats[]{ticks[0].statistics(), ticks[1].statistics(), ticks[2].statistics()},
                heap.getUsed(), heap.getCommitted(), heap.getMax(), cpu, players, maxPlayers);
    }
}
