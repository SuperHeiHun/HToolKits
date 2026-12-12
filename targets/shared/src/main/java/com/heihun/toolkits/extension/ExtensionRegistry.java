package com.heihun.toolkits.extension;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Pending extension registry filled by normally discovered extension Mods before common setup. */
public final class ExtensionRegistry {
    private final Map<String, HtkExtension> extensions = new LinkedHashMap<String, HtkExtension>();
    private boolean frozen;

    public synchronized void register(HtkExtension extension) {
        if (frozen) throw new IllegalStateException("Extension registry is frozen");
        if (extension == null || extension.descriptor() == null) throw new IllegalArgumentException("Extension is required");
        String id = extension.descriptor().id();
        if (extensions.containsKey(id)) throw new IllegalArgumentException("Duplicate extension ID: " + id);
        extensions.put(id, extension);
    }

    synchronized Map<String, HtkExtension> freezeAndSnapshot() {
        frozen = true;
        return Collections.unmodifiableMap(new LinkedHashMap<String, HtkExtension>(extensions));
    }
    public synchronized boolean isFrozen() { return frozen; }
}
