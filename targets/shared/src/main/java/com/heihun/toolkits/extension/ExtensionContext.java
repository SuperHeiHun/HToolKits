package com.heihun.toolkits.extension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/** Narrow, non-sandboxed extension context. The extension remains in the Loader/JVM trust boundary. */
public final class ExtensionContext {
    private final ExtensionDescriptor descriptor;
    private final String hostVersion;
    private final ExtensionSide runtimeSide;
    private final Logger logger;
    private final List<AutoCloseable> resources = new ArrayList<AutoCloseable>();

    ExtensionContext(ExtensionDescriptor descriptor, String hostVersion, ExtensionSide runtimeSide, Logger logger) {
        this.descriptor = descriptor;
        this.hostVersion = hostVersion;
        this.runtimeSide = runtimeSide;
        this.logger = logger;
    }

    public ExtensionDescriptor descriptor() { return descriptor; }
    public String hostVersion() { return hostVersion; }
    public ExtensionSide runtimeSide() { return runtimeSide; }
    public Logger logger() { return logger; }
    public synchronized void own(AutoCloseable resource) {
        if (resource == null) throw new IllegalArgumentException("Extension resource is required");
        resources.add(resource);
    }
    synchronized void closeResources() throws Exception {
        Exception failure = null;
        for (int index = resources.size() - 1; index >= 0; index--) {
            try { resources.get(index).close(); }
            catch (Exception error) { if (failure == null) failure = error; else failure.addSuppressed(error); }
        }
        resources.clear();
        if (failure != null) throw failure;
    }
}
