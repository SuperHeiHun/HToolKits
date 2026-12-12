package com.heihun.toolkits.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/** Narrow Loader-neutral services and cleanup ownership for an initialized module. */
public final class ModuleContext {
    private final ModuleDescriptor descriptor;
    private final ModuleRuntimeSide runtimeSide;
    private final Logger logger;
    private final Map<Class<?>, Object> services;
    private final List<ModuleResource> resources = new ArrayList<ModuleResource>();
    private boolean closed;

    ModuleContext(ModuleDescriptor descriptor, ModuleRuntimeSide runtimeSide, Logger logger, Map<Class<?>, Object> services) {
        this.descriptor = descriptor;
        this.runtimeSide = runtimeSide;
        this.logger = logger;
        this.services = Collections.unmodifiableMap(new LinkedHashMap<Class<?>, Object>(services));
    }

    public ModuleDescriptor descriptor() { return descriptor; }
    public ModuleRuntimeSide runtimeSide() { return runtimeSide; }
    public Logger logger() { return logger; }

    public synchronized <T> T service(Class<T> type) {
        if (type == null) throw new IllegalArgumentException("Service type is required");
        Object service = services.get(type);
        if (service == null) return null;
        return type.cast(service);
    }

    public synchronized void own(ModuleResource resource) {
        if (closed) throw new IllegalStateException("Module context is already closed");
        if (resource == null) throw new IllegalArgumentException("Module resource is required");
        resources.add(resource);
    }

    synchronized void closeResources() throws Exception {
        if (closed) return;
        closed = true;
        Exception failure = null;
        for (int index = resources.size() - 1; index >= 0; index--) {
            try {
                resources.get(index).close();
            } catch (Exception error) {
                if (failure == null) failure = error;
                else failure.addSuppressed(error);
            }
        }
        resources.clear();
        if (failure != null) throw failure;
    }
}
