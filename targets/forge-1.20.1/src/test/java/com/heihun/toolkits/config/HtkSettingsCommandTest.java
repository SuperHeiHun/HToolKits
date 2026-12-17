package com.heihun.toolkits.config;

import org.junit.jupiter.api.Test;
import com.heihun.toolkits.config.core.HudPosition;
import com.heihun.toolkits.config.core.OutlineColor;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HtkSettingsCommandTest {
    @Test void bladeCommandsAndFourRowsShareCornersIndependently() {
        var backend = new FakeBackend();
        assertTrue(HtkSettingsCommand.apply("hud", "kills", "bottom_right", backend).success);
        assertTrue(HtkSettingsCommand.apply("hud", "souls", "off", backend).success);
        assertEquals("BOTTOM_RIGHT", backend.values.get("hud.kills"));
        assertEquals("OFF", backend.values.get("hud.souls"));
        var rows = new HudPosition.Rows();
        for (int i = 0; i < 4; i++) {
            var bottom = HudPosition.BOTTOM_RIGHT;
            var top = HudPosition.TOP_LEFT;
            assertEquals(166 - i * 12, bottom.y(180, 9, rows.next(bottom)));
            assertEquals(5 + i * 12, top.y(180, 9, rows.next(top)));
        }
    }

    @Test void reconnectValidatesWholeSecondsAndUnlimitedAttempts() {
        var backend = new FakeBackend();
        assertTrue(HtkSettingsCommand.apply("reconnect", "enabled", "on", backend).success);
        assertTrue(HtkSettingsCommand.apply("reconnect", "attempts", "-1", backend).success);
        assertTrue(HtkSettingsCommand.apply("reconnect", "delay", "8", backend).success);
        assertFalse(HtkSettingsCommand.apply("reconnect", "attempts", "-2", backend).success);
        for (String invalid : new String[]{"0", "-1", "1.5", "86401"})
            assertFalse(HtkSettingsCommand.apply("reconnect", "delay", invalid, backend).success);
        assertEquals("-1.0", backend.values.get("reconnect.attempts"));
        assertEquals("8.0", backend.values.get("reconnect.delay"));
    }

    @Test void weatherAndHudRejectInvalidChanges() {
        FakeBackend backend = new FakeBackend();
        assertTrue(HtkSettingsCommand.apply("weather", "hide", "on", backend).success);
        assertFalse(HtkSettingsCommand.apply("weather", "hide", "auto", backend).success);
        assertEquals("true", backend.values.get("weather.hide"));
        assertTrue(HtkSettingsCommand.apply("hud", "fps", "top_right", backend).success);
        assertFalse(HtkSettingsCommand.apply("hud", "fps", "center", backend).success);
        assertTrue(HtkSettingsCommand.apply("hud", "coords", "off", backend).success);
        assertEquals("TOP_RIGHT", backend.values.get("hud.fps"));
        assertEquals("OFF", backend.values.get("hud.coords"));
    }

    @Test void bothRowsStayInsideEachCorner() {
        for (var pos : new HudPosition[]{HudPosition.TOP_LEFT, HudPosition.TOP_RIGHT,
                HudPosition.BOTTOM_LEFT, HudPosition.BOTTOM_RIGHT}) {
            boolean bottom = pos == HudPosition.BOTTOM_LEFT || pos == HudPosition.BOTTOM_RIGHT;
            boolean right = pos == HudPosition.TOP_RIGHT || pos == HudPosition.BOTTOM_RIGHT;
            assertEquals(right ? 265 : 5, pos.x(320, 50));
            assertEquals(bottom ? 166 : 5, pos.y(180, 9, false));
            assertEquals(bottom ? 154 : 17, pos.y(180, 9, true));
        }
        assertEquals("X: -1  Y: 64  Z: -456", HudPosition.coordinates(-0.1, 64.9, -456));
    }

    @Test void filterCommandsAllowPhrasesAndChannelSpecificClear() {
        FakeBackend backend = new FakeBackend();
        assertTrue(HtkSettingsCommand.apply("filter", "actionbar", "hello world|公告", backend).success);
        assertFalse(HtkSettingsCommand.apply("filter", "unknown", "abc", backend).success);
        assertEquals("hello world|公告", backend.values.get("actionbar"));
        assertTrue(HtkSettingsCommand.apply("filter", "actionbar", "clear", backend).success);
        assertEquals("", backend.values.get("actionbar"));
        assertTrue(HtkSettingsCommand.apply("freelook", "collision", "on", backend).success);
        assertEquals("true", backend.values.get("freelook.collision"));
    }

    @Test void chatPrefixAndPortalInventoryHaveBooleanCommandSwitches() {
        FakeBackend backend = new FakeBackend();
        assertTrue(HtkSettingsCommand.apply("chat", "prefix", "on", backend).success);
        assertEquals("true", backend.values.get("chat.prefix"));
        assertTrue(HtkSettingsCommand.apply("gui", "portal", "off", backend).success);
        assertEquals("false", backend.values.get("gui.portal"));
        assertFalse(HtkSettingsCommand.apply("chat", "prefix", "yes", backend).success);
    }

    @Test void noFogRejectsInvalidValuesWithoutChangingState() {
        FakeBackend backend = new FakeBackend();
        assertTrue(HtkSettingsCommand.apply("nofog", "enabled", "on", backend).success);
        assertFalse(HtkSettingsCommand.apply("nofog", "enabled", "-1", backend).success);
        assertEquals("true", backend.values.get("nofog.enabled"));
        assertTrue(HtkSettingsCommand.apply("nofog", "enabled", "off", backend).success);
        assertEquals("false", backend.values.get("nofog.enabled"));
    }

    @Test void mapSoundRequiresARegisteredIdOrSpecialMode() {
        FakeBackend backend = new FakeBackend();
        for (String id : new String[]{"default", "off", "example:sound.click"})
            assertTrue(HtkSettingsCommand.apply("map", "sound", id, backend).success);
        for (String bad : new String[]{"no namespace", "example:", "other:missing"})
            assertFalse(HtkSettingsCommand.apply("map", "sound", bad, backend).success);
        assertEquals("example:sound.click", backend.values.get("map.sound"));
    }

    @Test void rgbCyclesThroughPrimaryColorsWithoutChangingOpacity() {
        FakeBackend backend = new FakeBackend();
        assertTrue(HtkSettingsCommand.apply("outline", "rgb", "on", backend).success);
        assertFalse(HtkSettingsCommand.apply("outline", "rgb", "invalid", backend).success);
        assertEquals("true", backend.values.get("outline.rgb"));
        assertEquals(0x80FF0000, OutlineColor.rainbow(0x80123456, 0));
        assertEquals(0x8000FF00, OutlineColor.rainbow(0x80123456, 2000));
        assertEquals(0x800000FF, OutlineColor.rainbow(0x80123456, 4000));
        assertEquals(0x80FF0000, OutlineColor.rainbow(0x80123456, 6000));
    }

    @Test void outlineAcceptsRgbAndRgbaWithoutOverwritingOnInvalidInput() {
        FakeBackend backend = new FakeBackend();
        assertTrue(HtkSettingsCommand.apply("outline", "color", "ff0000", backend).success);
        assertEquals(0xFFFF0000, backend.color);
        assertTrue(HtkSettingsCommand.apply("outline", "color", "#12Ab3480", backend).success);
        assertEquals(0x8012AB34, backend.color);
        assertEquals("12AB3480", OutlineColor.format(backend.color));
        assertEquals(128 / 255F, OutlineColor.alpha(backend.color));
        for (String bad : new String[]{"", "#123", "1234567", "ABCDEF00FF", "12345Z", "-12345", "123456 on"}) {
            assertFalse(HtkSettingsCommand.apply("outline", "color", bad, backend).success);
            assertEquals(0x8012AB34, backend.color);
        }
        assertTrue(HtkSettingsCommand.apply("outline", "enabled", "off", backend).success);
        assertEquals("false", backend.values.get("outline.enabled"));
    }

    @Test
    void acceptsBooleanAndNumberSettingsAndNormalizesNames() {
        FakeBackend backend = new FakeBackend();
        HtkSettingsCommand.Result tab = HtkSettingsCommand.apply("TabTPS", "BossBar", "on", backend);
        HtkSettingsCommand.Result gamma = HtkSettingsCommand.apply("gamma", "value", "-250", backend);
        HtkSettingsCommand.Result source = HtkSettingsCommand.apply("tabtps", "source", "off", backend);
        assertTrue(tab.success);
        assertTrue(gamma.success);
        assertTrue(source.success);
        assertEquals("true", backend.values.get("tabtps.bossbar"));
        assertEquals("false", backend.values.get("tabtps.source"));
        assertEquals("-250.0", backend.values.get("gamma.value"));
    }

    @Test
    void rejectsUnknownKeysMalformedBooleansAndNonFiniteNumbers() {
        FakeBackend backend = new FakeBackend();
        assertFalse(HtkSettingsCommand.apply("tabtps", "toggle", "on", backend).success);
        assertFalse(HtkSettingsCommand.apply("tabtps", "tab", "toggle", backend).success);
        assertFalse(HtkSettingsCommand.apply("gamma", "value", "NaN", backend).success);
        assertFalse(HtkSettingsCommand.apply("freelook", "distance", "not-a-number", backend).success);
        assertTrue(backend.values.isEmpty());
    }

    @Test
    void backendValidationFailureIsReportedWithoutPretendingToApply() {
        FakeBackend backend = new FakeBackend();
        backend.reject = true;
        HtkSettingsCommand.Result result = HtkSettingsCommand.apply("gamma", "value", "10", backend);
        assertFalse(result.success);
        assertEquals("rejected", result.message);
        assertTrue(backend.values.isEmpty());
    }

    private static final class FakeBackend implements HtkSettingsCommand.Backend {
        @Override public void setHud(String key, HudPosition position) {
            values.put("hud." + key, position.name());
        }
        @Override public void setFilter(com.heihun.toolkits.config.core.TextFilters.Channel channel, String text) {
            values.put(channel.key(), text);
        }
        @Override public boolean setMapSound(String id) {
            if (id.equals("other:missing")) return false;
            values.put("map.sound", id);
            return true;
        }
        private int color;
        @Override public void setOutlineColor(int argb) { color = argb; }
        private final Map<String, String> values = new HashMap<>();
        private boolean reject;
        @Override public void setBoolean(String category, String key, boolean value) {
            if (reject) throw new IllegalArgumentException("rejected");
            values.put(category + "." + key, Boolean.toString(value));
        }
        @Override public void setNumber(String category, String key, double value) {
            if (reject) throw new IllegalArgumentException("rejected");
            values.put(category + "." + key, Double.toString(value));
        }
    }
}
