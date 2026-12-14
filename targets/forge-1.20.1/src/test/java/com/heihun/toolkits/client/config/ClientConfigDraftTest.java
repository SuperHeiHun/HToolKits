package com.heihun.toolkits.client.config;

import com.heihun.toolkits.tabtps.TpsSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ClientConfigDraftTest {
    @Test void groupsSameNamedEffectsByNamespaceWithoutLosingIds() {
        var groups = ClientConfigDraft.groupEffects(java.util.List.of("a:speed", "minecraft:speed", "a:slow"));
        assertEquals(java.util.List.of("a:speed", "a:slow"), groups.get("a"));
        assertEquals(java.util.List.of("minecraft:speed"), groups.get("minecraft"));
    }

    @TempDir Path directory;
    private static final ClientConfigDraft.VisualSettings VISUALS = new ClientConfigDraft.VisualSettings(false, 10, true, true, false, true);

    @Test
    void editingOrDiscardingADraftDoesNotChangeLiveSettingsOrFiles() throws Exception {
        Path file = directory.resolve("client.properties");
        TpsSettings settings = new TpsSettings(file);
        byte[] original = Files.readAllBytes(file);
        ClientConfigDraft draft = new ClientConfigDraft(VISUALS, settings);
        draft.gammaEnabled = true;
        draft.gammaValue = -250;
        draft.mapSafeMode = false;
        draft.setEnabled("tab.enabled", true);
        draft.setEnabled("source.enabled", false);
        draft.setText("tab.modules", "tps,memory");
        assertFalse(settings.enabled(TpsSettings.Display.TAB));
        assertTrue(settings.sourceEnabled());
        assertEquals(Arrays.asList("tps", "mspt", "ping"), settings.modules(TpsSettings.Display.TAB));
        assertArrayEquals(original, Files.readAllBytes(file));
        assertTrue(VISUALS.mapSafeMode());
    }

    @Test
    void snapshotIsDetachedAndApplyPersistsWithoutDroppingUnknownSettings() throws Exception {
        Path file = directory.resolve("client.properties");
        Files.writeString(file, "custom.value=keep\ntab.enabled=false\nsource.enabled=true\n", StandardCharsets.ISO_8859_1);
        TpsSettings settings = new TpsSettings(file);
        Properties snapshot = settings.snapshot();
        snapshot.setProperty("tab.enabled", "true");
        assertFalse(settings.enabled(TpsSettings.Display.TAB));
        settings.apply(snapshot);
        assertTrue(settings.enabled(TpsSettings.Display.TAB));
        TpsSettings reloaded = new TpsSettings(file);
        assertTrue(reloaded.enabled(TpsSettings.Display.TAB));
        assertEquals("keep", reloaded.snapshot().getProperty("custom.value"));
    }

    @Test
    void savingWritesTheWholeDraftOnceAndDoesNotImplicitlyEnableGamma() {
        Path file = directory.resolve("client.properties");
        TpsSettings settings = new TpsSettings(file);
        ClientConfigDraft draft = new ClientConfigDraft(VISUALS, settings);
        draft.gammaValue = -500;
        draft.noFog = true;
        draft.outlineEnabled = true;
        draft.outlineColor = 0x00123456;
        draft.outlineRgb = true;
        draft.nightVision = true;
        draft.mapSafeMode = false;
        draft.setEnabled("tab.enabled", true);
        draft.setEnabled("source.enabled", false);
        draft.setText("tab.modules", "cpu,tps,cpu,unknown");
        draft.setBossFill(ClientConfigDraft.BossFill.REVERSE_TPS);
        AtomicReference<ClientConfigDraft.VisualSettings> saved = new AtomicReference<>();
        draft.apply(values -> {
            assertNull(saved.get());
            saved.set(values);
        }, settings);
        assertEquals(new ClientConfigDraft.VisualSettings(false, -500, true, true, true, false, true, 0x00123456, true, true), saved.get());
        TpsSettings reloaded = new TpsSettings(file);
        assertTrue(reloaded.enabled(TpsSettings.Display.TAB));
        assertFalse(reloaded.sourceEnabled());
        assertEquals(Arrays.asList("cpu", "tps"), reloaded.modules(TpsSettings.Display.TAB));
        assertEquals("REVERSE_TPS", reloaded.snapshot().getProperty("bossbar.fill"));
    }

    @Test
    void gammaValidationRejectsNonFiniteAndOutOfRangeValuesBeforeAnySave() throws Exception {
        Path file = directory.resolve("client.properties");
        TpsSettings settings = new TpsSettings(file);
        byte[] original = Files.readAllBytes(file);
        for (double value : new double[]{-500.01, 500.01, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            ClientConfigDraft draft = new ClientConfigDraft(VISUALS, settings);
            draft.gammaValue = value;
            draft.setEnabled("tab.enabled", true);
            assertThrows(IllegalArgumentException.class, () -> draft.apply(ignored -> fail("Visual settings must not save"), settings));
            assertFalse(settings.enabled(TpsSettings.Display.TAB));
            assertArrayEquals(original, Files.readAllBytes(file));
        }
    }

    @Test
    void gammaRangeIncludesBothBoundariesAndNegativeValues() {
        TpsSettings settings = new TpsSettings(directory.resolve("client.properties"));
        ClientConfigDraft draft = new ClientConfigDraft(VISUALS, settings);
        for (double value : new double[]{-500, -1, 0, 0.5, 500}) {
            draft.gammaValue = value;
            AtomicReference<ClientConfigDraft.VisualSettings> saved = new AtomicReference<>();
            draft.apply(saved::set, settings);
            assertEquals(value, saved.get().gammaValue());
            assertFalse(saved.get().gammaEnabled());
        }
    }

    @Test
    void failedTabTpsSaveRollsBackVisualBackend() throws Exception {
        Path blocked = directory.resolve("blocked.properties");
        Files.createDirectory(blocked);
        Files.write(blocked.resolve("block-replacement"), new byte[]{1});
        TpsSettings settings = new TpsSettings(blocked);
        ClientConfigDraft draft = new ClientConfigDraft(VISUALS, settings);
        draft.gammaEnabled = true;
        draft.outlineEnabled = true;
        draft.outlineColor = 0x80402010;
        draft.noFog = true;
        draft.outlineRgb = true;
        AtomicReference<ClientConfigDraft.VisualSettings> live = new AtomicReference<>(VISUALS);
        assertThrows(IllegalStateException.class, () -> draft.apply(live::set, settings));
        assertEquals(VISUALS, live.get());
        assertFalse(settings.enabled(TpsSettings.Display.TAB));
    }

    @Test
    void textColorAndFillEditsStayCompatibleWithTheExistingPropertiesFormat() {
        TpsSettings settings = new TpsSettings(directory.resolve("client.properties"));
        ClientConfigDraft draft = new ClientConfigDraft(VISUALS, settings);
        draft.setText("separator", "x".repeat(100));
        assertEquals(64, draft.text("separator").length());
        for (ClientConfigDraft.TextColor color : ClientConfigDraft.TextColor.values()) {
            draft.setColor("color.good", color);
            assertEquals(color, draft.color("color.good"));
            assertEquals(String.valueOf(color.code), draft.text("color.good"));
        }
        draft.setText("color.good", "invalid");
        assertEquals(ClientConfigDraft.TextColor.GRAY, draft.color("color.good"));
        for (ClientConfigDraft.BossFill fill : ClientConfigDraft.BossFill.values()) {
            draft.setBossFill(fill);
            assertEquals(fill, draft.bossFill());
        }
    }

    @Test
    void malformedExistingSourceValueIsVisibleAndDraftsDoNotResetServerPolicies() throws Exception {
        Path file = directory.resolve("client.properties");
        Files.writeString(file, "source.enabled=invalid\nbossbar.fill=invalid\ncolor.good=INVALID\ncustom.value=keep\n", StandardCharsets.ISO_8859_1);
        ClientConfigDraft draft = new ClientConfigDraft(VISUALS, new TpsSettings(file));
        assertTrue(draft.enabled("source.enabled"));
        assertEquals(ClientConfigDraft.BossFill.TPS, draft.bossFill());
        assertEquals(ClientConfigDraft.TextColor.GRAY, draft.color("color.good"));
        assertFalse(Files.exists(directory.resolve("htoolkits-tabtps-server.properties")));
    }
}
