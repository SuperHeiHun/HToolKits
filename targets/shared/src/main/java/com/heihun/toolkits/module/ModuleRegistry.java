package com.heihun.toolkits.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Ordered discovery registry. Registration freezes when a manager resolves it. */
public final class ModuleRegistry {
    private final Map<String, HtkModule> modules = new LinkedHashMap<String, HtkModule>();
    private boolean frozen;

    public synchronized void register(HtkModule module) {
        if (frozen) throw new IllegalStateException("Module registry is frozen");
        if (module == null || module.descriptor() == null) throw new IllegalArgumentException("Module and descriptor are required");
        String id = module.descriptor().id();
        if (modules.containsKey(id)) throw new IllegalArgumentException("Duplicate module ID: " + id);
        modules.put(id, module);
    }

    synchronized Map<String, HtkModule> freezeAndSnapshot() {
        frozen = true;
        return Collections.unmodifiableMap(new LinkedHashMap<String, HtkModule>(modules));
    }

    public synchronized List<ModuleDescriptor> descriptors() {
        List<ModuleDescriptor> result = new ArrayList<ModuleDescriptor>();
        for (HtkModule module : modules.values()) result.add(module.descriptor());
        return Collections.unmodifiableList(result);
    }

    public synchronized boolean isFrozen() { return frozen; }
}
