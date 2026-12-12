package com.heihun.toolkits.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Optional status bridge for target bootstraps; it never creates or loads Loader classes. */
public final class BuiltinModuleRuntime {
    private static final List<ModuleManager> MANAGERS = new ArrayList<ModuleManager>();

    private BuiltinModuleRuntime() { }

    public static synchronized void attach(ModuleManager manager) {
        if (manager == null || MANAGERS.contains(manager)) return;
        MANAGERS.add(manager);
    }

    public static synchronized String status(String id) {
        ModuleManager manager = managerFor(id);
        if (manager != null) return manager.status(id).state().name();
        return "NOT_INITIALIZED";
    }

    /** Runtime gate for hooks that were installed during loader startup. */
    public static synchronized boolean isEnabled(String id) {
        ModuleManager manager = managerFor(id);
        return manager == null || manager.status(id).state() == ModuleState.ENABLED;
    }

    /** Changes a runtime-capable built-in module without exposing the manager to loader code. */
    public static synchronized ModuleManager.ModuleActionResult setEnabled(String id, boolean enabled) {
        ModuleManager manager = managerFor(id);
        if (manager == null) throw new IllegalArgumentException("Unknown or uninitialized module ID: " + id);
        return manager.setEnabled(id, enabled);
    }

    private static ModuleManager managerFor(String id) {
        for (ModuleManager manager : MANAGERS) {
            try {
                manager.status(id);
                return manager;
            } catch (IllegalArgumentException ignored) {
                // This manager owns another side's subset.
            }
        }
        return null;
    }

    public static synchronized Map<String, String> statusSnapshot() {
        Map<String, String> result = new LinkedHashMap<String, String>();
        for (ModuleDescriptor descriptor : ModuleCatalog.builtIns()) result.put(descriptor.id(), status(descriptor.id()));
        return Collections.unmodifiableMap(result);
    }

    public static synchronized void clearForTests() { MANAGERS.clear(); }
}
