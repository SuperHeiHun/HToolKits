package com.heihun.toolkits.tabtps;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.jupiter.api.Assertions.*;

/** Each case gets fresh Java-only telemetry classes, independent of the JUnit execution order. */
class MetricsSampleInitializationTest {
    private static final String PACKAGE = "com.heihun.toolkits.tabtps.";

    @ParameterizedTest(name = "cold start through {0}")
    @ValueSource(strings = {"sample", "unknown", "stats", "emptyWindow", "populatedWindow", "server", "client"})
    void everyFirstUseCanCreateWaitingAndEstimatedSamples(String firstUse) throws Exception {
        URL classes = MetricsSample.class.getProtectionDomain().getCodeSource().getLocation();
        try (URLClassLoader loader = new URLClassLoader(new URL[]{classes}, ClassLoader.getPlatformClassLoader())) {
            Class<?> sampleType = Class.forName(PACKAGE + "MetricsSample", false, loader);
            Class<?> statsType = Class.forName(PACKAGE + "MetricsSample$TickStats", false, loader);
            assertSame(loader, sampleType.getClassLoader());
            assertSame(loader, statsType.getClassLoader());
            initializeFirst(loader, sampleType, statsType, firstUse);

            Class<?> clientType = Class.forName(PACKAGE + "ClientMetrics", true, loader);
            Object client = clientType.getConstructor().newInstance();
            Object view = assertDoesNotThrow(() -> clientType.getMethod("view", long.class, int.class).invoke(client, 0L, 2));
            assertEquals("WAITING", view.getClass().getField("source").get(view).toString());
            Object waiting = view.getClass().getField("sample").get(view);
            for (int i = 0; i < 4; i++) assertEquals(-1.0D, sampleType.getMethod("tps", int.class).invoke(waiting, i));
            assertUnavailableServerMetrics(waiting, statsType);

            Object peer = new Object();
            clientType.getMethod("ensureConnection", Object.class).invoke(client, peer);
            clientType.getMethod("timePacket", long.class, long.class).invoke(client, 100L, 0L);
            clientType.getMethod("timePacket", long.class, long.class).invoke(client, 120L, 2_000_000_000L);
            Object estimatedView = assertDoesNotThrow(() -> clientType.getMethod("view", long.class, int.class)
                    .invoke(client, 2_000_000_000L, 2));
            assertEquals("ESTIMATED", estimatedView.getClass().getField("source").get(estimatedView).toString());
            Object clientSample = estimatedView.getClass().getField("sample").get(estimatedView);
            for (int i = 0; i < 4; i++) assertEquals(10.0D, sampleType.getMethod("tps", int.class).invoke(clientSample, i));
            assertUnavailableServerMetrics(clientSample, statsType);

            double[] rates = {12, 13, 14, 15};
            Object estimated = assertDoesNotThrow(() -> sampleType.getMethod("estimated", double[].class, int.class)
                    .invoke(null, rates, 2));
            for (int i = 0; i < 4; i++) assertEquals(rates[i], sampleType.getMethod("tps", int.class).invoke(estimated, i));
            assertUnavailableServerMetrics(estimated, statsType);
            Object unknown = statsType.getField("UNKNOWN").get(null);
            assertNotNull(unknown);
            assertSame(unknown, sampleType.getField("UNKNOWN_STATS").get(null));
            assertEquals(2, sampleType.getField("players").get(estimated));
        }
    }

    private static void initializeFirst(ClassLoader loader, Class<?> sampleType, Class<?> statsType, String firstUse) throws Exception {
        switch (firstUse) {
            case "sample" -> sampleType.getField("UNKNOWN_STATS").get(null);
            case "unknown" -> statsType.getField("UNKNOWN").get(null);
            case "stats" -> statsType.getConstructor(double.class, double.class, double.class).newInstance(5.0D, 1.0D, 10.0D);
            case "emptyWindow", "populatedWindow" -> {
                Class<?> timesType = Class.forName(PACKAGE + "TickTimes", true, loader);
                Object times = timesType.getConstructor(int.class).newInstance(100);
                if (firstUse.equals("populatedWindow")) timesType.getMethod("add", long.class).invoke(times, 5_000_000L);
                timesType.getMethod("statistics").invoke(times);
            }
            case "server" -> {
                Class<?> serverType = Class.forName(PACKAGE + "ServerMetrics", true, loader);
                Object server = serverType.getConstructor().newInstance();
                serverType.getMethod("snapshot", int.class, int.class).invoke(server, 1, 20);
            }
            case "client" -> {
                Class<?> clientType = Class.forName(PACKAGE + "ClientMetrics", true, loader);
                Object client = clientType.getConstructor().newInstance();
                clientType.getMethod("view", long.class, int.class).invoke(client, 0L, 1);
            }
            default -> throw new AssertionError(firstUse);
        }
    }

    private static void assertUnavailableServerMetrics(Object sample, Class<?> statsType) throws Exception {
        Class<?> sampleType = sample.getClass();
        for (int i = 0; i < 3; i++) {
            Object stats = sampleType.getMethod("tickTimes", int.class).invoke(sample, i);
            assertNotNull(stats);
            for (String field : new String[]{"average", "min", "max"}) assertEquals(-1.0D, statsType.getField(field).get(stats));
        }
        for (String field : new String[]{"heapUsed", "heapCommitted", "heapMax"}) assertEquals(-1L, sampleType.getField(field).get(sample));
        assertEquals(-1.0D, sampleType.getField("cpuPercent").get(sample));
    }
}
