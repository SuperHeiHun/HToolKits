package com.heihun.toolkits.tabtps;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class SourceDisplayTest {
    @TempDir Path directory;

    @Test
    void measuredAndEstimatedLabelsAreCompactInBothLanguages() {
        for (boolean zh : new boolean[]{false, true}) {
            assertEquals("[S]", TpsFormatter.source(ClientMetrics.Source.SERVER, zh));
            assertEquals("[C]", TpsFormatter.source(ClientMetrics.Source.ESTIMATED, zh));
        }
        assertEquals("[等待数据]", TpsFormatter.source(ClientMetrics.Source.WAITING, true));
        assertEquals("[Waiting for data]", TpsFormatter.source(ClientMetrics.Source.WAITING, false));
    }

    @Test
    void sourceDefaultsVisibleAndIsWrittenToNewConfigurations() throws Exception {
        Path file = directory.resolve("client.properties");
        TpsSettings settings = new TpsSettings(file);
        assertTrue(settings.sourceEnabled());
        assertEquals("true", properties(file).getProperty("source.enabled"));
        for (TpsSettings.Display display : TpsSettings.Display.values()) assertFalse(settings.enabled(display));
    }

    @Test
    void existingConfigurationsGainTheOptionWithoutLosingPreferences() throws Exception {
        Path file = write("tab.enabled=true\ntab.modules=memory,tps\nseparator= / \ncustom.setting=keep\n");
        TpsSettings settings = new TpsSettings(file);
        assertTrue(settings.sourceEnabled());
        assertTrue(settings.enabled(TpsSettings.Display.TAB));
        Properties saved = properties(file);
        assertEquals("true", saved.getProperty("source.enabled"));
        assertEquals("memory,tps", saved.getProperty("tab.modules"));
        assertEquals("/ ", saved.getProperty("separator"));
        assertEquals("keep", saved.getProperty("custom.setting"));
    }

    @Test
    void malformedExistingConfigurationIsNotOverwrittenByMigration() throws Exception {
        Path file = write("separator=\\uGGGG\n");
        byte[] original = Files.readAllBytes(file);
        TpsSettings settings = new TpsSettings(file);
        assertTrue(settings.sourceEnabled());
        assertArrayEquals(original, Files.readAllBytes(file));
    }

    @Test
    void onlyExplicitFalseHidesTheSourceAndSurvivesDisplayToggles() throws Exception {
        for (String value : new String[]{"true", "invalid", "", "false", " FALSE "}) {
            TpsSettings settings = new TpsSettings(write("source.enabled=" + value + "\n"));
            boolean expected = !value.trim().equalsIgnoreCase("false");
            assertEquals(expected, settings.sourceEnabled(), value);
            settings.setEnabled(TpsSettings.Display.TAB, true);
            assertEquals(expected, new TpsSettings(directory.resolve("client.properties")).sourceEnabled(), value);
        }
    }

    @Test
    void everyDisplayUsesSingleBracketSourceMarkers() {
        TpsSettings settings = new TpsSettings(directory.resolve("client.properties"));
        for (ClientMetrics.Source source : ClientMetrics.Source.values()) {
            for (TpsSettings.Display display : TpsSettings.Display.values()) {
                for (boolean zh : new boolean[]{false, true}) {
                    String text = plain(TpsFormatter.summary(view(source), settings, display, 20, zh));
                    assertTrue(text.startsWith(TpsFormatter.source(source, zh) + " | TPS: "), text);
                    assertFalse(text.contains("[["), text);
                    assertFalse(text.contains("Server measured") || text.contains("Client estimated"), text);
                }
            }
        }
    }

    @Test
    void hidingTheSourcePreservesMetricsWithoutLeavingLeadingSeparators() throws Exception {
        String modules = "tab.modules=tps,mspt,memory,cpu\nbossbar.modules=tps,mspt,memory,cpu\n"
                + "actionbar.modules=tps,mspt,memory,cpu\n";
        TpsSettings visible = new TpsSettings(write(modules));
        TpsSettings hidden = new TpsSettings(write(modules + "source.enabled=false\n"));
        for (ClientMetrics.Source source : ClientMetrics.Source.values()) {
            for (TpsSettings.Display display : TpsSettings.Display.values()) {
                for (boolean zh : new boolean[]{false, true}) {
                    String shown = plain(TpsFormatter.summary(view(source), visible, display, 20, zh));
                    String text = plain(TpsFormatter.summary(view(source), hidden, display, 20, zh));
                    assertEquals(shown.substring((TpsFormatter.source(source, zh) + " | ").length()), text);
                    assertTrue(text.startsWith("TPS: "), text);
                    assertFalse(text.contains("[S]") || text.contains("[C]"), text);
                }
            }
        }
    }

    @Test
    void hiddenEstimatedLabelsDoNotHideUnavailableValuesOrEstimateWarnings() throws Exception {
        TpsSettings settings = new TpsSettings(write("source.enabled=false\ntab.modules=tps,mspt,memory,cpu\n"));
        ClientMetrics.View estimated = view(ClientMetrics.Source.ESTIMATED);
        String text = plain(TpsFormatter.summary(estimated, settings, TpsSettings.Display.TAB, 20, false));
        assertTrue(text.contains("MSPT: N/A"));
        assertTrue(text.contains("Heap: N/A"));
        assertTrue(text.contains("CPU: N/A"));
        for (boolean zh : new boolean[]{false, true}) {
            List<String> shown = TpsFormatter.tickInfo(estimated, zh, true);
            List<String> hidden = TpsFormatter.tickInfo(estimated, zh, false);
            assertEquals("[HToolKits TabTPS]", plain(hidden.get(0)));
            assertEquals(shown.subList(1, shown.size()), hidden.subList(1, hidden.size()));
            assertTrue(hidden.get(hidden.size() - 1).contains(zh ? "TPS 估算" : "Estimated TPS"));
        }
        // Server queries keep the default source label independently of client settings.
        assertEquals("[HToolKits TabTPS] [S]", plain(TpsFormatter.tickInfo(view(ClientMetrics.Source.SERVER), false).get(0)));
    }

    @Test
    void clientQueriesRespectTheSettingForEverySourceAndLanguage() throws Exception {
        for (boolean show : new boolean[]{true, false}) {
            ClientMonitor monitor = new ClientMonitor(write("source.enabled=" + show + "\n"));
            for (ClientMetrics.Source source : ClientMetrics.Source.values()) {
                for (boolean zh : new boolean[]{false, true}) {
                    for (String command : new String[]{"tickinfo", "mspt", "memory", "mem", "ram"}) {
                        Object connection = new Object();
                        monitor.metrics.reset(connection);
                        long now = System.nanoTime();
                        if (source == ClientMetrics.Source.SERVER) {
                            monitor.metrics.receive(connection, ClientMetricsTest.measured(), now);
                        } else if (source == ClientMetrics.Source.ESTIMATED) {
                            monitor.metrics.timePacket(100, now - 1_000_000_000L);
                            monitor.metrics.timePacket(120, now);
                        }
                        List<String> replies = new ArrayList<>();
                        monitor.execute(command, new String[0], "", Collections.emptyList(), zh, replies::add);
                        String text = plain(String.join("\n", replies));
                        assertEquals(show, text.contains(TpsFormatter.source(source, zh)), command + ": " + text);
                        if (!show && (command.equals("memory") || command.equals("mem") || command.equals("ram"))) {
                            assertTrue(text.startsWith("Heap used/max: "), text);
                        }
                    }
                }
            }
        }
    }

    @Test
    void sourceSettingChangesApplyImmediatelyInBothDirections() throws Exception {
        ClientMonitor monitor = new ClientMonitor(write("source.enabled=true\n"));
        for (boolean show : new boolean[]{false, true}) {
            monitor.settings.setSourceEnabled(show);
            assertEquals(show, monitor.settings.sourceEnabled());
            String text = TpsFormatter.summary(view(ClientMetrics.Source.SERVER), monitor.settings, TpsSettings.Display.TAB, 20, false);
            assertEquals(show, text.contains("[S]"));
        }
    }

    private Path write(String content) throws Exception {
        Path file = directory.resolve("client.properties");
        Files.write(file, content.getBytes(StandardCharsets.ISO_8859_1));
        return file;
    }

    private static Properties properties(Path file) throws Exception {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) { properties.load(input); }
        return properties;
    }

    private static ClientMetrics.View view(ClientMetrics.Source source) {
        MetricsSample sample = source == ClientMetrics.Source.SERVER ? ClientMetricsTest.measured()
                : MetricsSample.estimated(source == ClientMetrics.Source.ESTIMATED
                        ? new double[]{10, 10, 10, 10} : new double[]{-1, -1, -1, -1}, 2);
        return new ClientMetrics.View(sample, source);
    }

    private static String plain(String text) { return text.replaceAll("\u00a7.", ""); }
}
