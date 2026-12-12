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
