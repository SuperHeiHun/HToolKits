package com.heihun.toolkits.extension;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/** Narrow, non-sandboxed extension context. The extension remains in the Loader/JVM trust boundary. */
public final class ExtensionContext {
    private final ExtensionDescriptor descriptor;
    private final String hostVersion;
    private final ExtensionSide runtimeSide;
    private final Logger logger;
    private final ExtensionRegistrar registrar;
    private final List<AutoCloseable> resources = new ArrayList<AutoCloseable>();
    private boolean closed;
    private boolean registrationsSealed;

    ExtensionContext(ExtensionDescriptor descriptor, String hostVersion, ExtensionSide runtimeSide, Logger logger,
                     ExtensionRegistrar registrar) {
        this.descriptor = descriptor;
        this.hostVersion = hostVersion;
        this.runtimeSide = runtimeSide;
        this.logger = logger;
        this.registrar = registrar;
    }

    public ExtensionDescriptor descriptor() { return descriptor; }
    public String hostVersion() { return hostVersion; }
    public ExtensionSide runtimeSide() { return runtimeSide; }
    public Logger logger() { return logger; }
    public List<ExtensionRegistrar.Registration<?>> registrations() { return registrar.registrations(descriptor.id()); }
    public synchronized void registerModule(ExtensionModule module) {
        ensureRegistrationOpen();
        own(registrar.registerModule(descriptor.id(), module));
    }
    public synchronized void registerConfig(ExtensionConfig config) {
        ensureRegistrationOpen();
        own(registrar.registerConfig(descriptor.id(), config));
    }
    public synchronized void registerEvent(ExtensionEvent event) {
        ensureRegistrationOpen();
        own(registrar.registerEvent(descriptor.id(), event));
    }
    public synchronized void registerCommand(ExtensionCommand command) {
        ensureRegistrationOpen();
        own(registrar.registerCommand(descriptor.id(), command));
    }
    public synchronized void own(AutoCloseable resource) {
        ensureOpen();
        if (resource == null) throw new IllegalArgumentException("Extension resource is required");
        resources.add(resource);
    }
    synchronized void closeResources() throws Exception {
        if (closed) return;
        closed = true;
        Throwable failure = null;
        for (int index = resources.size() - 1; index >= 0; index--) {
            try { resources.get(index).close(); }
            catch (Exception | LinkageError error) {
                if (failure == null) failure = error;
                else if (failure != error) failure.addSuppressed(error);
            }
        }
        resources.clear();
        if (failure instanceof Exception) throw (Exception) failure;
        if (failure instanceof LinkageError) throw (LinkageError) failure;
    }

    synchronized void sealRegistrations() {
        ensureOpen();
        registrationsSealed = true;
    }

    private void ensureOpen() {
        if (closed) throw new IllegalStateException("Extension context is already closed");
    }

    private void ensureRegistrationOpen() {
        ensureOpen();
        if (registrationsSealed) throw new IllegalStateException("Extension contribution registration is closed");
    }
}
