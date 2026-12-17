package com.heihun.toolkits.client;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.heihun.toolkits.config.ClientConfig;
import com.heihun.toolkits.config.core.HudPosition;
import com.heihun.toolkits.config.core.TextFilters.Channel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ClientStateTest {
    @Test void bladePositionsSurviveOtherHudEditsAndReload() {
        assertEquals(HudPosition.OFF, ClientState.getKillsPosition());
        assertEquals(HudPosition.OFF, ClientState.getSoulsPosition());
        ClientState.setHud("kills", HudPosition.BOTTOM_LEFT);
        ClientState.setHud("souls", HudPosition.TOP_RIGHT);
        ClientState.setHud("coords", HudPosition.TOP_LEFT);
        ClientState.loadConfig();
        assertEquals(HudPosition.BOTTOM_LEFT, ClientState.getKillsPosition());
        assertEquals(HudPosition.TOP_RIGHT, ClientState.getSoulsPosition());
    }

    @Test void reconnectSurvivesOtherMiscEditsAndReload() {
        assertFalse(ClientState.getReconnect().enabled);
        ClientState.setReconnect("enabled", 1);
        ClientState.setReconnect("attempts", -1);
        ClientState.setReconnect("delay", 12);
        ClientState.setHideWeather(true);
        ClientState.loadConfig();
        assertTrue(ClientState.getReconnect().enabled);
        assertEquals(-1, ClientState.getReconnect().attempts);
        assertEquals(12, ClientState.getReconnect().delay);
    }

    @Test void miscSettingsSurviveIndependentEditsAndReload() {
        assertEquals(HudPosition.OFF, ClientState.getFpsPosition());
        assertEquals(HudPosition.OFF, ClientState.getCoordsPosition());
        assertFalse(ClientState.isWeatherHidden());
        var draft = ClientState.getFilters().draft();
        draft.put(Channel.CHAT, "广告");
        ClientState.saveMisc(draft, HudPosition.TOP_LEFT, HudPosition.BOTTOM_RIGHT, false);
        ClientState.setHud("fps", HudPosition.TOP_RIGHT);
        ClientState.setHideWeather(true);
        ClientState.loadConfig();
        assertTrue(ClientState.getFilters().blocks(Channel.CHAT, "广告"));
        assertEquals(HudPosition.TOP_RIGHT, ClientState.getFpsPosition());
        assertEquals(HudPosition.BOTTOM_RIGHT, ClientState.getCoordsPosition());
        assertTrue(ClientState.isWeatherHidden());
    }

    @Test void filtersAreIndependentAndMatchFormattedLiteralTextAfterReload() {
        var draft = ClientState.getFilters().draft();
        draft.put(Channel.TITLE, " | 欢迎回来 |[VIP]||");
        draft.put(Channel.CHAT, "Daily bonus");
        assertFalse(ClientState.getFilters().blocks(Channel.CHAT, "Daily bonus"));
        ClientState.saveFilters(draft);
        draft.clear();
        ClientState.loadConfig();
        var filters = ClientState.getFilters();
        assertTrue(filters.blocks(Channel.TITLE, "§a欢迎§b回来！"));
        assertTrue(filters.blocks(Channel.TITLE, "hello [vip]"));
        assertFalse(filters.blocks(Channel.TITLE, "VIP"));
        assertFalse(filters.blocks(Channel.TITLE, null));
        assertFalse(filters.blocks(Channel.SUBTITLE, "欢迎回来"));
        assertTrue(filters.blocks(Channel.CHAT, "DAILY BONUS!"));
        assertFalse(filters.blocks(Channel.ACTIONBAR, "DAILY BONUS!"));
    }

    @Test void fogRemovalPersistsIndependentlyOfNightVision() {
        assertFalse(ClientState.isNoFogRuntimeEnabled());
        ClientState.setNoFogEnabled(true);
        ClientState.loadConfig();
        assertTrue(ClientState.isNoFogRuntimeEnabled());
        assertFalse(ClientState.isNightVisionEnabled());
        ClientState.setNightVisionEnabled(true);
        ClientState.setNoFogEnabled(false);
        ClientState.loadConfig();
        assertFalse(ClientState.isNoFogRuntimeEnabled());
        assertTrue(ClientState.isNightVisionEnabled());
    }

    @Test void mapSoundPersistsAndInvalidInputDoesNotChangeSafeMode() {
        assertEquals("default", ClientState.getMapSound());
        ClientState.applyMapSettings(false, "minecraft:ui.button.click");
        assertThrows(IllegalArgumentException.class, () -> ClientState.applyMapSettings(true, "bad id"));
        assertFalse(ClientState.isMapSafeMode());
        ClientState.loadConfig();
        assertEquals("minecraft:ui.button.click", ClientState.getMapSound());
        ClientState.applyMapSettings(true, "off");
        assertEquals("off", config.get("map.sound"));
    }

    @TempDir
    Path directory;
    private CommentedFileConfig config;

    @BeforeEach
    void loadFreshConfig() {
        config = CommentedFileConfig.builder(directory.resolve("gamma-client.toml")).sync().build();
        config.load();
        ClientConfig.SPEC.setConfig(config);
        ClientState.loadConfig();
    }

    @AfterEach
    void closeConfig() {
        config.close();
    }

    @Test
    void rgbEnablesOutlineAndPreservesStaticColorAcrossReloadAndToggle() {
        ClientState.setOutline(false, 0x80665544);
        ClientState.setOutlineRgb(true);
        assertTrue(ClientState.isOutlineEnabled());
        ClientState.setOutlineEnabled(false);
        ClientState.loadConfig();
        assertTrue(ClientState.isOutlineRgb());
        assertFalse(ClientState.isOutlineEnabled());
        ClientState.setOutlineEnabled(true);
        assertEquals(128, ClientState.renderOutlineColor() >>> 24);
        ClientState.setOutlineRgb(false);
        assertEquals(0x80665544, ClientState.renderOutlineColor());
    }

    @Test
    void outlineDefaultsToVanillaAndRetainsColorWhenDisabled() {
        assertFalse(ClientState.useOutlineColor());
        ClientState.setOutline(true, 0x80123456);
        assertTrue(ClientState.useOutlineColor());
        ClientState.setOutline(false, ClientState.getOutlineColor());
        try (CommentedFileConfig reloaded = CommentedFileConfig.of(directory.resolve("gamma-client.toml"))) {
            reloaded.load();
            assertEquals(false, reloaded.get("visuals.blockOutlineEnabled"));
            assertEquals("12345680", reloaded.get("visuals.blockOutlineColor"));
        }
        ClientState.loadConfig();
        assertFalse(ClientState.useOutlineColor());
        assertEquals(0x80123456, ClientState.getOutlineColor());
    }

    @Test
    void newInstallStartsDisabledWithGammaSixteen() {
        assertFalse(ClientState.isGammaEnabled());
        assertFalse(ClientState.isEnhancedGammaEnabled());
        assertFalse(ClientState.isGammaLockEnabled());
        assertFalse(ClientState.isNightVisionEnabled());
        assertTrue(ClientState.isMapSafeMode());
        assertEquals(16.0D, ClientState.getGammaValue());
        assertFalse(ClientState.hasOriginalGammaCaptured());
    }

    @Test
    void settingGammaEnablesItAndOffRemembersValue() {
        ClientState.setGamma(0.5D);
        assertTrue(ClientState.isGammaEnabled());
        ClientState.setGammaEnabled(false);
        assertFalse(ClientState.isGammaEnabled());
        assertEquals(0.5D, ClientState.getGammaValue());
        ClientState.toggleGamma();
        assertTrue(ClientState.isGammaEnabled());
        assertEquals(0.5D, ClientState.getGammaValue());
    }

    @Test
    void gammaAndNightVisionSwitchIndependently() {
        ClientState.setGamma(-250.0D);
        ClientState.toggleNightVision();
        assertTrue(ClientState.isGammaEnabled());
        assertTrue(ClientState.isNightVisionEnabled());
        ClientState.toggleGamma();
        assertFalse(ClientState.isGammaEnabled());
        assertTrue(ClientState.isNightVisionEnabled());
        ClientState.toggleNightVision();
        assertFalse(ClientState.isNightVisionEnabled());
        assertEquals(-250.0D, ClientState.getGammaValue());
    }

    @Test
    void enhancedModeLockAndOriginalGammaAreStoredIndependently() {
        ClientState.setEnhancedGammaEnabled(true);
        ClientState.setGammaLockEnabled(true);
        ClientState.captureOriginalGamma(0.65D);

        assertTrue(ClientState.isEnhancedGammaEnabled());
        assertTrue(ClientState.isGammaLockEnabled());
        assertTrue(ClientState.hasOriginalGammaCaptured());
        assertEquals(0.65D, ClientState.getOriginalGammaValue());

        ClientState.clearOriginalGamma();
        assertFalse(ClientState.hasOriginalGammaCaptured());
        assertTrue(ClientState.isEnhancedGammaEnabled());
        assertTrue(ClientState.isGammaLockEnabled());
    }

    @Test
    void settingsSurviveReloadFromDisk() {
        ClientState.setGamma(42.25D);
        ClientState.setGammaEnabled(false);
        ClientState.setEnhancedGammaEnabled(true);
        ClientState.setGammaLockEnabled(true);
        ClientState.captureOriginalGamma(0.75D);
        ClientState.setNightVisionEnabled(true);
        try (CommentedFileConfig reloaded = CommentedFileConfig.of(directory.resolve("gamma-client.toml"))) {
            reloaded.load();
            assertEquals(42.25D, (double) reloaded.get("visuals.gammaValue"));
            assertEquals(false, reloaded.get("visuals.gammaEnabled"));
            assertEquals(true, reloaded.get("visuals.enhancedGammaEnabled"));
            assertEquals(true, reloaded.get("visuals.gammaLockEnabled"));
            assertEquals(true, reloaded.get("visuals.originalGammaCaptured"));
            assertEquals(0.75D, (double) reloaded.get("visuals.originalGammaValue"));
            assertEquals(true, reloaded.get("visuals.nightVisionEnabled"));
        }
    }

    @Test
    void chatPrefixAndPortalInventorySettingsPersistIndependently() {
        assertTrue(ClientState.isChatPrefixEnabled());
        assertFalse(ClientState.isPortalInventoryEnabled());
        ClientState.setChatPrefixEnabled(false);
        ClientState.setPortalInventoryEnabled(true);
        ClientState.loadConfig();
        assertFalse(ClientState.isChatPrefixEnabled());
        assertTrue(ClientState.isPortalInventoryEnabled());
        try (CommentedFileConfig reloaded = CommentedFileConfig.of(directory.resolve("gamma-client.toml"))) {
            reloaded.load();
            assertEquals(false, reloaded.get("chat.prefixEnabled"));
            assertEquals(true, reloaded.get("gui.allowInventoryInPortal"));
        }
    }

    @Test
    void invalidGammaDoesNotChangeState() {
        for (double value : new double[] {-500.01D, 500.01D, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> ClientState.setGamma(value));
        }
        assertFalse(ClientState.isGammaEnabled());
        assertEquals(16.0D, ClientState.getGammaValue());
    }

    @Test
    void mapSafeModeDefaultsOnAndYaclApplyPersistsItWithoutChangingGammaOrOriginalValue() {
        ClientState.captureOriginalGamma(0.75D);
        ClientState.applySettings(false, -250, false, false, false, false);
        assertFalse(ClientState.isMapSafeMode());
        assertFalse(ClientState.isGammaEnabled());
        assertEquals(0.75D, ClientState.getOriginalGammaValue());
        assertTrue(ClientState.hasOriginalGammaCaptured());
        try (CommentedFileConfig reloaded = CommentedFileConfig.of(directory.resolve("gamma-client.toml"))) {
            reloaded.load();
            assertEquals(false, reloaded.get("map.safemode"));
        }
        ClientState.loadConfig();
        assertFalse(ClientState.isMapSafeMode());
    }

    @Test
    void invalidSettingsCannotChangeMapSafeModeBeforeGammaValidation() {
        assertThrows(IllegalArgumentException.class, () -> ClientState.applySettings(false, Double.NaN, false, false, false, false));
        assertTrue(ClientState.isMapSafeMode());
    }

    @Test
    void existingVisualSettingsWithoutAMapCategoryGainSafeModeWithoutResettingValues() {
        ClientState.setGamma(-125);
        ClientState.setNightVisionEnabled(true);
        config.remove("map");
        config.save();
        ClientConfig.SPEC.setConfig(config);
        ClientState.loadConfig();
        assertTrue(ClientState.isMapSafeMode());
        assertTrue(ClientState.isGammaEnabled());
        assertTrue(ClientState.isNightVisionEnabled());
        assertEquals(-125, ClientState.getGammaValue());
    }
}
