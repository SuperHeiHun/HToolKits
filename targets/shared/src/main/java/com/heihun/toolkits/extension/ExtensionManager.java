package com.heihun.toolkits.extension;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashSet;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Isolates experimental extensions; it does not load classes or provide a security sandbox. */
public final class ExtensionManager {
    private final String hostVersion;
    private final ExtensionSide runtimeSide;
    private final Logger logger;
    private final Map<String, HtkExtension> extensions;
    private final Map<String, ExtensionStatus> statuses = new LinkedHashMap<String, ExtensionStatus>();
    private List<String> order = Collections.emptyList();
    private boolean resolved;
    private boolean stopped;

    public ExtensionManager(ExtensionRegistry registry, String hostVersion, ExtensionSide runtimeSide, Logger logger) {
        if (registry == null || hostVersion == null || runtimeSide == null || logger == null)
            throw new IllegalArgumentException("Extension registry, host version, side and logger are required");
        com.heihun.toolkits.module.ModuleVersion.parse(hostVersion);
        this.hostVersion = hostVersion;
        this.runtimeSide = runtimeSide;
        this.logger = logger;
        this.extensions = registry.freezeAndSnapshot();
        for (HtkExtension extension : extensions.values()) statuses.put(extension.descriptor().id(), new ExtensionStatus(extension.descriptor()));
    }

    public synchronized void resolve() {
        ensureRunning();
        if (resolved) return;
        LinkedHashSet<String> resolvedIds = new LinkedHashSet<String>();
        for (String id : extensions.keySet()) {
            try {
                resolvedIds.addAll(ExtensionDependencyResolver.resolveOne(id, extensions, hostVersion, runtimeSide));
            } catch (RuntimeException error) {
                ExtensionStatus status = statuses.get(id);
                status.state = ExtensionState.FAILED;
                status.message = "Dependency or side resolution failed";
                status.failure = error;
                logger.log(Level.WARNING, "Extension resolution failed: " + id, error);
            }
        }
        for (String id : resolvedIds) {
            ExtensionStatus status = statuses.get(id);
            if (status.state == ExtensionState.DISCOVERED) status.state = ExtensionState.RESOLVED;
        }
        order = new java.util.ArrayList<String>(resolvedIds);
        resolved = true;
    }

    public synchronized void initialize() {
        resolve();
        ensureRunning();
        for (String id : order) initializeOne(id);
    }

    private void initializeOne(String id) {
        ExtensionStatus status = statuses.get(id);
        if (status.state != ExtensionState.RESOLVED) return;
        for (ExtensionDependency dependency : status.descriptor.dependencies()) {
            ExtensionStatus required = statuses.get(dependency.extensionId());
            if (required == null || required.state != ExtensionState.ENABLED) {
                status.state = ExtensionState.FAILED;
                status.message = "Required dependency is not enabled: " + dependency.extensionId();
                status.failure = required == null ? null : required.failure;
                return;
            }
        }
        ExtensionContext context = new ExtensionContext(status.descriptor, hostVersion, runtimeSide, logger);
        status.context = context;
        try {
            extensions.get(id).initialize(context);
            status.state = ExtensionState.ENABLED;
            status.message = "Initialized";
        } catch (Exception error) {
            fail(status, "Initialization failed", error);
        } catch (LinkageError error) {
            fail(status, "Optional extension linkage failed", error);
        }
    }

    private void fail(ExtensionStatus status, String message, Throwable error) {
        status.state = ExtensionState.FAILED;
        status.message = message;
        status.failure = error;
        cleanup(status);
        logger.log(Level.WARNING, "Extension failed: " + status.descriptor.id(), error);
    }

    public synchronized void reload() {
        ensureResolved();
        for (String id : order) {
            ExtensionStatus status = statuses.get(id);
            if (status.state != ExtensionState.ENABLED) continue;
            try { extensions.get(id).reload(status.context); }
            catch (Exception error) { fail(status, "Reload failed", error); }
            catch (LinkageError error) { fail(status, "Optional extension linkage failed during reload", error); }
        }
    }

    public synchronized void shutdown() {
        if (stopped) return;
        if (resolved) for (int index = order.size() - 1; index >= 0; index--) {
            ExtensionStatus status = statuses.get(order.get(index));
            if (status.state == ExtensionState.ENABLED || status.state == ExtensionState.FAILED) stopOne(status);
        }
        stopped = true;
    }

    private void stopOne(ExtensionStatus status) {
        try { if (status.context != null) extensions.get(status.descriptor.id()).shutdown(status.context); }
        catch (Exception error) { status.failure = error; logger.log(Level.WARNING, "Extension shutdown failed", error); }
        finally { cleanup(status); status.state = ExtensionState.STOPPED; status.message = "Stopped"; }
    }

    private void cleanup(ExtensionStatus status) {
        if (status.context == null) return;
        try { status.context.closeResources(); }
        catch (Exception error) { status.failure = error; logger.log(Level.WARNING, "Extension resource cleanup failed", error); }
        status.context = null;
    }

    public synchronized ExtensionStatus status(String id) {
        ExtensionStatus status = statuses.get(id);
        if (status == null) throw new IllegalArgumentException("Unknown extension ID: " + id);
        return status.copy();
    }

    public synchronized List<ExtensionStatus> statuses() {
        java.util.ArrayList<ExtensionStatus> result = new java.util.ArrayList<ExtensionStatus>();
        for (ExtensionStatus status : statuses.values()) result.add(status.copy());
        return Collections.unmodifiableList(result);
    }

    private void ensureResolved() { ensureRunning(); if (!resolved) throw new IllegalStateException("Resolve and initialize extensions first"); }
    private void ensureRunning() { if (stopped) throw new IllegalStateException("Extension manager is stopped"); }

    public static final class ExtensionStatus {
        private final ExtensionDescriptor descriptor;
        private ExtensionState state = ExtensionState.DISCOVERED;
        private String message = "Discovered";
        private Throwable failure;
        private ExtensionContext context;
        private ExtensionStatus(ExtensionDescriptor descriptor) { this.descriptor = descriptor; }
        private ExtensionStatus copy() {
            ExtensionStatus copy = new ExtensionStatus(descriptor);
            copy.state = state; copy.message = message; copy.failure = failure;
            return copy;
        }
        public ExtensionDescriptor descriptor() { return descriptor; }
        public ExtensionState state() { return state; }
        public String message() { return message; }
        public Throwable failure() { return failure; }
    }
}
