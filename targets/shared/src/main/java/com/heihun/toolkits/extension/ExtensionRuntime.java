package com.heihun.toolkits.extension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/** Pending-registration bridge used by normally Loader-discovered extension Mods. */
public final class ExtensionRuntime {
    private static final List<HtkExtension> PENDING = new ArrayList<HtkExtension>();
    private static volatile ExtensionManager manager;

    private ExtensionRuntime() { }

    public static synchronized void register(HtkExtension extension) {
        if (manager != null) throw new IllegalStateException("Extensions are already initialized");
        if (extension == null || extension.descriptor() == null) throw new IllegalArgumentException("Extension is required");
        for (HtkExtension existing : PENDING)
            if (existing.descriptor().id().equals(extension.descriptor().id()))
                throw new IllegalArgumentException("Duplicate extension ID: " + extension.descriptor().id());
        PENDING.add(extension);
    }

    public static synchronized void initialize(String hostVersion, ExtensionSide side, Logger logger) {
        if (manager != null) return;
        ExtensionRegistry registry = new ExtensionRegistry();
        for (HtkExtension extension : PENDING) registry.register(extension);
        PENDING.clear();
        manager = new ExtensionManager(registry, hostVersion, side, logger);
        manager.initialize();
    }

    public static String status(String id) {
        ExtensionManager current = manager;
        if (current == null) return "NOT_INITIALIZED";
        try { return current.status(id).state().name(); }
        catch (IllegalArgumentException ignored) { return "NOT_REGISTERED"; }
    }

    public static Map<String, String> statusSnapshot() {
        ExtensionManager current = manager;
        if (current == null) return Collections.emptyMap();
        Map<String, String> result = new LinkedHashMap<String, String>();
        for (ExtensionManager.ExtensionStatus status : current.statuses()) result.put(status.descriptor().id(), status.state().name());
        return Collections.unmodifiableMap(result);
    }

    static ExtensionManager managerForTests() { return manager; }
    public static synchronized void clearForTests() { PENDING.clear(); manager = null; }
}
