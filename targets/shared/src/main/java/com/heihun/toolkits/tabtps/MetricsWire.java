package com.heihun.toolkits.tabtps;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Fixed-size, versioned protocol: no client-controlled allocation or arbitrary text. */
public final class MetricsWire {
    public static final int VERSION = 1;
    public static final int LENGTH = 148;

    private MetricsWire() {}

    public static byte[] encode(MetricsSample sample) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream(LENGTH);
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeInt(VERSION);
            for (int i = 0; i < 4; i++) out.writeDouble(sample.tps(i));
            for (int i = 0; i < 3; i++) {
                MetricsSample.TickStats stats = sample.tickTimes(i);
                out.writeDouble(stats.average);
                out.writeDouble(stats.min);
                out.writeDouble(stats.max);
            }
            out.writeLong(sample.heapUsed);
            out.writeLong(sample.heapCommitted);
            out.writeLong(sample.heapMax);
            out.writeDouble(sample.cpuPercent);
            out.writeInt(sample.players);
            out.writeInt(sample.maxPlayers);
            return bytes.toByteArray();
        } catch (IOException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    public static MetricsSample decode(byte[] bytes) {
        if (bytes.length != LENGTH) throw new IllegalArgumentException("Invalid telemetry length.");
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes));
            if (in.readInt() != VERSION) throw new IllegalArgumentException("Unsupported telemetry version.");
            double[] tps = new double[4];
            for (int i = 0; i < tps.length; i++) tps[i] = in.readDouble();
            MetricsSample.TickStats[] stats = new MetricsSample.TickStats[3];
            for (int i = 0; i < stats.length; i++) {
                stats[i] = new MetricsSample.TickStats(in.readDouble(), in.readDouble(), in.readDouble());
            }
            return new MetricsSample(tps, stats, in.readLong(), in.readLong(), in.readLong(), in.readDouble(), in.readInt(), in.readInt());
        } catch (IOException error) {
            throw new IllegalArgumentException("Truncated telemetry.", error);
        }
    }
}
