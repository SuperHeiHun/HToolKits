package com.heihun.toolkits.integration;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Read-only bridge consumed by optional UI code; target adapters own manager construction. */
public final class IntegrationRuntime {
    private static volatile IntegrationManager manager;

    private IntegrationRuntime() { }

    public static void install(IntegrationManager value) { manager = value; }

    public static String status(String id) {
        IntegrationManager current = manager;
        if (current == null) return "NOT_INITIALIZED";
        try { return current.status(id).state().name(); }
        catch (IllegalArgumentException ignored) { return "NOT_REGISTERED"; }
    }

    /** Version reported by the target Loader probe, or an empty value when unavailable. */
    public static String version(String id) {
        IntegrationManager current = manager;
        if (current == null) return "";
        try { return current.status(id).version(); }
        catch (IllegalArgumentException ignored) { return ""; }
    }

    /** Human-readable probe/initialization message; stack traces remain logger-only. */
    public static String message(String id) {
        IntegrationManager current = manager;
        if (current == null) return "Integration manager is not initialized";
        try { return current.status(id).message(); }
        catch (IllegalArgumentException ignored) { return "Integration is not registered"; }
    }

    public static Map<String, String> statusSnapshot() {
        IntegrationManager current = manager;
        if (current == null) return Collections.emptyMap();
        Map<String, String> result = new LinkedHashMap<String, String>();
        for (IntegrationManager.IntegrationStatus status : current.statuses())
            result.put(status.descriptor().id(), status.state().name());
        return Collections.unmodifiableMap(result);
    }

    public static void clearForTests() { manager = null; }
}
