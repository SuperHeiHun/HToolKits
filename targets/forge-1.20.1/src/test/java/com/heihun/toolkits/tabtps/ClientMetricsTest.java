package com.heihun.toolkits.tabtps;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClientMetricsTest {
    static MetricsSample measured() {
        MetricsSample.TickStats stats = new MetricsSample.TickStats(5, 1, 10);
        return new MetricsSample(new double[]{19, 18, 17, 16}, new MetricsSample.TickStats[]{stats, stats, stats},
                100, 200, 300, 20, 2, 20);
    }

    @Test
    void clientWaitsForTwoTimePacketsAndDoesNotInventMsptOrHeap() {
        ClientMetrics metrics = new ClientMetrics();
        metrics.reset(new Object());
        metrics.timePacket(100, 0);
        assertEquals(ClientMetrics.Source.WAITING, metrics.view(0, 2).source);
        metrics.timePacket(120, 2_000_000_000L);
        ClientMetrics.View view = metrics.view(2_000_000_000L, 2);
        assertEquals(ClientMetrics.Source.ESTIMATED, view.source);
        assertEquals(10, view.sample.tps(0), 1e-6);
        assertUnavailableServerMetrics(view.sample);
    }

    @Test
    void onlyClientEstimateIsCappedAtVanillaTwentyTps() {
        ClientMetrics metrics = new ClientMetrics();
        metrics.reset(new Object());
        metrics.timePacket(0, 0);
        metrics.timePacket(20, 100_000_000);
        assertEquals(20, metrics.view(100_000_000, 0).sample.tps(0));
    }

    @Test
    void realMetricsTakePriorityAndExpireInsteadOfRemainingForever() {
        Object peer = new Object();
        ClientMetrics metrics = new ClientMetrics();
        metrics.reset(peer);
        metrics.receive(peer, measured(), 0);
        assertEquals(ClientMetrics.Source.SERVER, metrics.view(1, 0).source);
        ClientMetrics.View expired = metrics.view(ClientMetrics.STALE_NANOS, 0);
        assertEquals(ClientMetrics.Source.WAITING, expired.source);
        assertUnavailableServerMetrics(expired.sample);
    }

    @Test
    void freshEstimateIsUsedWhenServerTelemetryExpires() {
        Object peer = new Object();
        ClientMetrics metrics = new ClientMetrics();
        metrics.reset(peer);
        metrics.receive(peer, measured(), 0);
        metrics.timePacket(100, 4_000_000_000L);
        metrics.timePacket(120, 5_000_000_000L);
        ClientMetrics.View fallback = metrics.view(5_000_000_000L, 1);
        assertEquals(ClientMetrics.Source.ESTIMATED, fallback.source);
        assertUnavailableServerMetrics(fallback.sample);
        ClientMetrics.View expired = metrics.view(10_000_000_000L, 1);
        assertEquals(ClientMetrics.Source.WAITING, expired.source);
        assertUnavailableServerMetrics(expired.sample);
    }

    @Test
    void reconnectRejectsOldPeerAndClearsAllHistory() {
        Object oldPeer = new Object();
        Object newPeer = new Object();
        ClientMetrics metrics = new ClientMetrics();
        metrics.reset(oldPeer);
        metrics.receive(oldPeer, measured(), 0);
        metrics.timePacket(100, 0);
        metrics.timePacket(120, 1_000_000_000L);
        metrics.ensureConnection(newPeer);
        metrics.receive(oldPeer, measured(), 2_000_000_000L);
        ClientMetrics.View waiting = metrics.view(3_000_000_000L, 0);
        assertEquals(ClientMetrics.Source.WAITING, waiting.source);
        for (int i = 0; i < 4; i++) assertEquals(-1, waiting.sample.tps(i));
        assertUnavailableServerMetrics(waiting.sample);
        metrics.receive(newPeer, measured(), 4_000_000_000L);
        assertEquals(ClientMetrics.Source.SERVER, metrics.view(4_000_000_001L, 0).source);
        metrics.ensureConnection(null);
        ClientMetrics.View disconnected = metrics.view(5_000_000_000L, 0);
        assertEquals(ClientMetrics.Source.WAITING, disconnected.source);
        assertUnavailableServerMetrics(disconnected.sample);
    }

    @Test
    void worldClockResetRequiresANewValidBaseline() {
        ClientMetrics metrics = new ClientMetrics();
        metrics.reset(new Object());
        metrics.timePacket(100, 0);
        metrics.timePacket(120, 1_000_000_000L);
        metrics.timePacket(0, 2_000_000_000L);
        assertEquals(ClientMetrics.Source.WAITING, metrics.view(2_000_000_000L, 0).source);
        metrics.timePacket(20, 3_000_000_000L);
        assertEquals(ClientMetrics.Source.ESTIMATED, metrics.view(3_000_000_000L, 0).source);
    }

    private static void assertUnavailableServerMetrics(MetricsSample sample) {
        for (int i = 0; i < 3; i++) {
            assertNotNull(sample.tickTimes(i));
            assertEquals(-1, sample.tickTimes(i).average);
            assertEquals(-1, sample.tickTimes(i).min);
            assertEquals(-1, sample.tickTimes(i).max);
        }
        assertEquals(-1, sample.heapUsed);
        assertEquals(-1, sample.heapCommitted);
        assertEquals(-1, sample.heapMax);
        assertEquals(-1, sample.cpuPercent);
    }
}
