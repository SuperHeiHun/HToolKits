package com.heihun.toolkits.tabtps;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MonitorSettingsTest {
    @TempDir Path directory;

    @Test
    void displaysDefaultOffAndTogglesPersist() {
        Path file = directory.resolve("client.properties");
        TpsSettings settings = new TpsSettings(file);
        for (TpsSettings.Display display : TpsSettings.Display.values()) assertFalse(settings.enabled(display));
        settings.setEnabled(TpsSettings.Display.TAB, true);
        TpsSettings reloaded = new TpsSettings(file);
        assertTrue(reloaded.enabled(TpsSettings.Display.TAB));
        assertFalse(reloaded.enabled(TpsSettings.Display.ACTIONBAR));
    }

    @Test
    void modulesAreWhitelistedAndBossFillIsClamped() throws Exception {
        Path file = directory.resolve("client.properties");
        Files.write(file, "tab.modules=memory,tps,unknown,tps\nbossbar.fill=REVERSE_TPS\n".getBytes(StandardCharsets.ISO_8859_1));
        TpsSettings settings = new TpsSettings(file);
        assertEquals(Arrays.asList("memory", "tps"), settings.modules(TpsSettings.Display.TAB));
        assertTrue(settings.bossProgress(ClientMetricsTest.measured()) >= 0);
        assertTrue(settings.bossProgress(ClientMetricsTest.measured()) <= 1);
    }

    @Test
    void simplifiedCommandSetsDisplaysAndRejectsTheRemovedToggleForm() {
        ClientMonitor monitor = new ClientMonitor(directory.resolve("client.properties"));
        List<String> replies = new ArrayList<>();
        monitor.execute("tabtps", new String[]{"tab", "on"}, "", Collections.emptyList(), true, replies::add);
        assertTrue(monitor.settings.enabled(TpsSettings.Display.TAB));
        monitor.execute("tabtps", new String[]{"toggle", "tab", "on"}, "", Collections.emptyList(), true, replies::add);
        assertTrue(monitor.settings.enabled(TpsSettings.Display.TAB));
        assertFalse(replies.isEmpty());
    }

    @Test
    void simplifiedCommandAcceptsOnlyTheThreeDisplayNames() {
        ClientMonitor monitor = new ClientMonitor(directory.resolve("client.properties"));
        List<String> replies = new ArrayList<>();
        monitor.execute("tabtps", new String[]{"bossbar", "on"}, "", Collections.emptyList(), true, replies::add);
        assertTrue(monitor.settings.enabled(TpsSettings.Display.BOSSBAR));
        monitor.execute("tabtps", new String[]{"actionbar", "invalid"}, "", Collections.emptyList(), true, replies::add);
        assertFalse(monitor.settings.enabled(TpsSettings.Display.ACTIONBAR));
    }

    @Test
    void pingCommandsUseOnlyServerProvidedPlayerListLatency() {
        ClientMonitor monitor = new ClientMonitor(directory.resolve("client.properties"));
        List<String> replies = new ArrayList<>();
        List<ClientMonitor.Ping> pings = Arrays.asList(new ClientMonitor.Ping("one", 10), new ClientMonitor.Ping("two", 30));
        monitor.execute("ping", new String[]{"two"}, "one", pings, false, replies::add);
        assertEquals("two: 30 ms", replies.get(0));
        monitor.execute("pingall", new String[0], "one", pings, false, replies::add);
        assertTrue(replies.get(1).contains("20 / 10 / 30"));
    }

    @Test
    void missingServerValuesAreExplicitlyUnavailableAndEstimatedSourceIsVisible() throws Exception {
        Path file = directory.resolve("client.properties");
        Files.write(file, "tab.modules=tps,mspt,memory,cpu\n".getBytes(StandardCharsets.ISO_8859_1));
        TpsSettings settings = new TpsSettings(file);
        MetricsSample sample = MetricsSample.estimated(new double[]{10, 10, 10, 10}, 2);
        String text = TpsFormatter.summary(new ClientMetrics.View(sample, ClientMetrics.Source.ESTIMATED), settings, TpsSettings.Display.TAB, 20, false);
        assertTrue(text.contains("[C]"));
        assertTrue(text.contains("MSPT: \u00a77N/A"));
        assertTrue(text.contains("Heap: \u00a7fN/A"));
        assertEquals("good", TpsFormatter.performance(18.5, false));
        assertEquals("low", TpsFormatter.performance(15, false));
        assertEquals("medium", TpsFormatter.performance(40, true));
    }

    @Test
    void serverPolicyCanDisableBroadcastAndPrivateFields() throws Exception {
        Path file = directory.resolve("server.properties");
        Files.write(file, "enabled=false\noperatorOnly=true\nshareMemory=false\nshareCpu=false\n".getBytes(StandardCharsets.ISO_8859_1));
        ServerTpsSettings settings = new ServerTpsSettings();
        settings.load(file);
        assertFalse(settings.enabled);
        assertTrue(settings.operatorOnly);
        assertFalse(settings.shareMemory);
        assertFalse(settings.shareCpu);
    }

    @Test
    void invalidServerPolicyFailsClosedInsteadOfPublishingPrivateMetrics() throws Exception {
        Path file = directory.resolve("server.properties");
        Files.write(file, "operatorOnly=not-a-boolean\n".getBytes(StandardCharsets.ISO_8859_1));
        ServerTpsSettings settings = new ServerTpsSettings();
        settings.load(file);
        assertFalse(settings.enabled);
        assertTrue(settings.operatorOnly);
        assertFalse(settings.shareMemory);
        assertFalse(settings.shareCpu);
    }

    @Test
    void unexpectedCommandArgumentsDoNotRunAQuery() {
        ClientMonitor monitor = new ClientMonitor(directory.resolve("client.properties"));
        List<String> replies = new ArrayList<>();
        monitor.execute("ping", new String[]{"one", "two"}, "one", Collections.emptyList(), false, replies::add);
        assertTrue(replies.get(0).contains("/tabtps <tab|bossbar|actionbar>"));
        replies.clear();
        monitor.execute("tickinfo", new String[]{"unexpected"}, "", Collections.emptyList(), false, replies::add);
        assertTrue(replies.get(0).contains("/tabtps <tab|bossbar|actionbar>"));
    }
}
