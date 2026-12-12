package com.heihun.toolkits.tabtps;

import org.junit.jupiter.api.Test;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;

class MetricsWireTest {
    @Test
    void roundTripsFixedSizeTelemetryIncludingAllWindows() {
        MetricsSample original = ClientMetricsTest.measured();
        byte[] bytes = MetricsWire.encode(original);
        assertEquals(MetricsWire.LENGTH, bytes.length);
        MetricsSample decoded = MetricsWire.decode(bytes);
        for (int i = 0; i < 4; i++) assertEquals(original.tps(i), decoded.tps(i));
        for (int i = 0; i < 3; i++) {
            assertEquals(original.tickTimes(i).average, decoded.tickTimes(i).average);
            assertEquals(original.tickTimes(i).min, decoded.tickTimes(i).min);
            assertEquals(original.tickTimes(i).max, decoded.tickTimes(i).max);
        }
        assertEquals(original.heapUsed, decoded.heapUsed);
        assertEquals(original.heapCommitted, decoded.heapCommitted);
        assertEquals(original.heapMax, decoded.heapMax);
        assertEquals(original.cpuPercent, decoded.cpuPercent);
        assertEquals(original.players, decoded.players);
        assertEquals(original.maxPlayers, decoded.maxPlayers);
    }

    @Test
    void rejectsWrongLengthAndUnknownProtocolVersion() {
        assertThrows(IllegalArgumentException.class, () -> MetricsWire.decode(new byte[0]));
        assertThrows(IllegalArgumentException.class, () -> MetricsWire.decode(new byte[MetricsWire.LENGTH + 1]));
        byte[] bytes = MetricsWire.encode(ClientMetricsTest.measured());
        ByteBuffer.wrap(bytes).putInt(2);
        assertThrows(IllegalArgumentException.class, () -> MetricsWire.decode(bytes));
    }

    @Test
    void rejectsNanInfinityAndInvalidCountsFromTheWire() {
        for (double invalid : new double[]{Double.NaN, Double.POSITIVE_INFINITY, -2}) {
            byte[] bytes = MetricsWire.encode(ClientMetricsTest.measured());
            ByteBuffer.wrap(bytes).putDouble(4, invalid);
            assertThrows(IllegalArgumentException.class, () -> MetricsWire.decode(bytes));
        }
        byte[] bytes = MetricsWire.encode(ClientMetricsTest.measured());
        ByteBuffer.wrap(bytes).putInt(MetricsWire.LENGTH - 8, -1);
        assertThrows(IllegalArgumentException.class, () -> MetricsWire.decode(bytes));
    }

    @Test
    void serverPrivacyPolicyRemovesHeapAndCpuBeforeEncoding() {
        MetricsSample privateSample = ClientMetricsTest.measured().withoutPrivateMetrics(false, false);
        MetricsSample decoded = MetricsWire.decode(MetricsWire.encode(privateSample));
        assertEquals(-1, decoded.heapUsed);
        assertEquals(-1, decoded.heapCommitted);
        assertEquals(-1, decoded.heapMax);
        assertEquals(-1, decoded.cpuPercent);
        assertEquals(19, decoded.tps(0));
    }

    @Test
    void sampleDefensivelyCopiesWindows() {
        double[] rates = {20, 20, 20, 20};
        MetricsSample.TickStats[] stats = {MetricsSample.UNKNOWN_STATS, MetricsSample.UNKNOWN_STATS, MetricsSample.UNKNOWN_STATS};
        MetricsSample sample = new MetricsSample(rates, stats, -1, -1, -1, -1, 0, 0);
        rates[0] = 0;
        stats[0] = null;
        assertEquals(20, sample.tps(0));
        assertNotNull(sample.tickTimes(0));
    }
}
