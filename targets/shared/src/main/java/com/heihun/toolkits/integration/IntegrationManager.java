package com.heihun.toolkits.integration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Resolves optional integrations without loading their API classes in the core. */
public final class IntegrationManager {
    private final IntegrationSide runtimeSide;
    private final Logger logger;
    private final Map<String, Registration> registrations = new LinkedHashMap<String, Registration>();
    private boolean resolved;

    public IntegrationManager(IntegrationSide runtimeSide, Logger logger) {
        if (runtimeSide == null || logger == null) throw new IllegalArgumentException("Integration side and logger are required");
        this.runtimeSide = runtimeSide;
        this.logger = logger;
    }

    public synchronized void register(IntegrationDescriptor descriptor, IntegrationProbe probe) {
        if (resolved) throw new IllegalStateException("Integration manager is already resolved");
        if (descriptor == null || probe == null) throw new IllegalArgumentException("Integration descriptor and probe are required");
        if (registrations.containsKey(descriptor.id())) throw new IllegalArgumentException("Duplicate integration ID: " + descriptor.id());
        registrations.put(descriptor.id(), new Registration(descriptor, probe));
    }

    public synchronized void resolve() {
        if (resolved) return;
        for (Registration registration : registrations.values()) {
            if (!applies(registration.descriptor.side())) {
                registration.state = IntegrationState.DISABLED;
                registration.message = "Not available on this side";
                continue;
            }
            try {
                ProbeResult result = registration.probe.probe(registration.descriptor);
                if (result == null) throw new IllegalStateException("Probe returned null");
                registration.state = result.state();
                registration.version = result.version();
                registration.message = result.message();
                if (registration.state == IntegrationState.AVAILABLE) {
                    boolean compatible;
                    try { compatible = registration.descriptor.versionRange().includes(registration.version); }
                    catch (IllegalArgumentException unknownVersion) { compatible = false; }
                    if (!compatible) {
                        registration.state = IntegrationState.INCOMPATIBLE;
                        registration.message = "Detected version is outside supported range "
                                + registration.descriptor.versionRange().source();
                    }
                }
            } catch (Exception error) {
                registration.state = IntegrationState.FAILED;
                registration.message = "Probe failed";
                registration.failure = error;
                logger.log(Level.WARNING, "Integration probe failed: " + registration.descriptor.id(), error);
            } catch (LinkageError error) {
                registration.state = IntegrationState.FAILED;
                registration.message = "Optional API linkage failed";
                registration.failure = error;
                logger.log(Level.WARNING, "Optional integration linkage failed: " + registration.descriptor.id(), error);
            }
        }
        resolved = true;
    }

    public synchronized void initializeAvailable() {
        resolve();
        for (Registration registration : registrations.values()) {
            if (registration.state != IntegrationState.AVAILABLE || registration.initialized) continue;
            try {
                registration.initialized = true;
                registration.probe.initialize(registration.descriptor);
                registration.message = "Initialized";
            } catch (Exception error) {
                registration.state = IntegrationState.FAILED;
                registration.message = "Initialization failed";
                registration.failure = error;
                logger.log(Level.WARNING, "Optional integration initialization failed: " + registration.descriptor.id(), error);
            } catch (LinkageError error) {
                registration.state = IntegrationState.FAILED;
                registration.message = "Optional API linkage failed during initialization";
                registration.failure = error;
                logger.log(Level.WARNING, "Optional integration linkage failed during initialization: " + registration.descriptor.id(), error);
            }
        }
    }

    public synchronized IntegrationStatus status(String id) {
        Registration registration = registrations.get(id);
        if (registration == null) throw new IllegalArgumentException("Unknown integration ID: " + id);
        return registration.snapshot();
    }

    public synchronized List<IntegrationStatus> statuses() {
        List<IntegrationStatus> result = new ArrayList<IntegrationStatus>();
        for (Registration registration : registrations.values()) result.add(registration.snapshot());
        return Collections.unmodifiableList(result);
    }

    private boolean applies(IntegrationSide side) {
        return side == IntegrationSide.COMMON || side == runtimeSide;
    }

    private static final class Registration {
        private final IntegrationDescriptor descriptor;
        private final IntegrationProbe probe;
        private IntegrationState state = IntegrationState.DISCOVERED;
        private String version = "";
        private String message = "Discovered";
        private Throwable failure;
        private boolean initialized;

        private Registration(IntegrationDescriptor descriptor, IntegrationProbe probe) {
            this.descriptor = descriptor;
            this.probe = probe;
        }

        private IntegrationStatus snapshot() { return new IntegrationStatus(descriptor, state, version, message, failure); }
    }

    public static final class IntegrationStatus {
        private final IntegrationDescriptor descriptor;
        private final IntegrationState state;
        private final String version;
        private final String message;
        private final Throwable failure;

        private IntegrationStatus(IntegrationDescriptor descriptor, IntegrationState state, String version,
                                  String message, Throwable failure) {
            this.descriptor = descriptor;
            this.state = state;
            this.version = version;
            this.message = message;
            this.failure = failure;
        }

        public IntegrationDescriptor descriptor() { return descriptor; }
        public IntegrationState state() { return state; }
        public String version() { return version; }
        public String message() { return message; }
        public Throwable failure() { return failure; }
    }
}
