package com.heihun.toolkits.tabtps;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Per-connection cache. Never derives MSPT or server memory from a client's FPS/JVM. */
public final class ClientMetrics {
    public static final long STALE_NANOS = 5_000_000_000L;
    private RollingAverage[] estimated;
    private Object connection;
    private MetricsSample serverSample;
    private long serverReceived;
    private long previousWorldTime;
    private long previousPacketNanos;
    private long lastEstimateNanos;
    private boolean hasTimePacket;
    private boolean hasEstimate;

    public ClientMetrics() { reset(null); }

    public void reset(Object connection) {
        this.connection = connection;
        serverSample = null;
        hasTimePacket = false;
        hasEstimate = false;
        estimated = new RollingAverage[]{new RollingAverage(5, false), new RollingAverage(60, false),
                new RollingAverage(300, false), new RollingAverage(900, false)};
    }

    public void ensureConnection(Object current) {
        if (connection != current) reset(current);
    }

    public void receive(Object source, MetricsSample sample, long now) {
        if (source != null && source == connection) {
            serverSample = sample;
            serverReceived = now;
        }
    }

    public void timePacket(long worldTime, long now) {
        if (connection == null) return;
        if (hasTimePacket) {
            long elapsed = now - previousPacketNanos;
            long delta = worldTime - previousWorldTime;
            // A world switch or a reset must establish a new baseline, not produce fake TPS.
            if (delta > 0 && delta <= 1200 && elapsed > 0) {
                BigDecimal rate = BigDecimal.valueOf(delta).multiply(BigDecimal.valueOf(1_000_000_000L))
                        .divide(BigDecimal.valueOf(elapsed), 30, RoundingMode.HALF_UP).min(BigDecimal.valueOf(20));
                for (RollingAverage window : estimated) window.add(rate, elapsed);
                lastEstimateNanos = now;
                hasEstimate = true;
            } else if (delta < 0 || delta > 1200) {
                hasEstimate = false;
                estimated = new RollingAverage[]{new RollingAverage(5, false), new RollingAverage(60, false),
                        new RollingAverage(300, false), new RollingAverage(900, false)};
            }
        }
        previousWorldTime = worldTime;
        previousPacketNanos = now;
        hasTimePacket = true;
    }

    public View view(long now, int players) {
        if (connection != null && serverSample != null && now - serverReceived < STALE_NANOS) {
            return new View(serverSample, Source.SERVER);
        }
        boolean fresh = connection != null && hasEstimate && now - lastEstimateNanos < STALE_NANOS;
        double[] rates = new double[4];
        for (int i = 0; i < rates.length; i++) rates[i] = fresh ? estimated[i].average() : -1;
        return new View(MetricsSample.estimated(rates, players), fresh ? Source.ESTIMATED : Source.WAITING);
    }

    public enum Source { SERVER, ESTIMATED, WAITING }

    public static final class View {
        public final MetricsSample sample;
        public final Source source;
        public View(MetricsSample sample, Source source) { this.sample = sample; this.source = source; }
    }
}
