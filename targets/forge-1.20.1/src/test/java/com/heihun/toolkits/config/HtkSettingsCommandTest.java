package com.heihun.toolkits.config;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HtkSettingsCommandTest {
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
