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
        for (ModuleManager manager : MANAGERS) {
            try {
                ModuleManager.ModuleStatus status = manager.status(id);
                return status.state().name();
            } catch (IllegalArgumentException ignored) {
                // This manager owns another side's subset.
            }
        }
        return "NOT_INITIALIZED";
    }

    public static synchronized Map<String, String> statusSnapshot() {
        Map<String, String> result = new LinkedHashMap<String, String>();
        for (ModuleDescriptor descriptor : ModuleCatalog.builtIns()) result.put(descriptor.id(), status(descriptor.id()));
        return Collections.unmodifiableMap(result);
    }

    public static synchronized void clearForTests() { MANAGERS.clear(); }
}
