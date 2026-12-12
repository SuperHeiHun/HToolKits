package com.heihun.toolkits.extension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Pending-registration bridge used by normally Loader-discovered extension Mods. */
public final class ExtensionRuntime {
    private static final List<HtkExtension> PENDING = new ArrayList<HtkExtension>();
    private static final List<RegistrationFailure> REGISTRATION_FAILURES = new ArrayList<RegistrationFailure>();
    private static ExtensionRegistrationRegistry REGISTRATIONS = new ExtensionRegistrationRegistry();
    private static volatile ExtensionManager manager;
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Extensions");

    private ExtensionRuntime() { }

    public static synchronized boolean register(HtkExtension extension) {
        String id = "<unknown>";
        try {
            if (extension == null || extension.descriptor() == null)
                return reject(id, "Extension and descriptor are required", null);
            id = extension.descriptor().id();
            if (manager != null) return reject(id, "Registration arrived after extension initialization", null);
            for (HtkExtension existing : PENDING)
                if (existing.descriptor().id().equals(id))
                    return reject(id, "Duplicate extension ID", null);
        } catch (RuntimeException | LinkageError error) {
            return reject(id, "Descriptor validation failed", error);
        }
        PENDING.add(extension);
        return true;
    }

    private static boolean reject(String id, String message, Throwable cause) {
        REGISTRATION_FAILURES.add(new RegistrationFailure(id, message, cause));
        LOGGER.log(Level.WARNING, "Rejected extension registration " + id + ": " + message, cause);
        return false;
    }

    public static synchronized void initialize(String hostVersion, ExtensionSide side, Logger logger) {
        if (manager != null) return;
        ExtensionRegistry registry = new ExtensionRegistry();
        for (HtkExtension extension : PENDING) registry.register(extension);
        PENDING.clear();
        manager = new ExtensionManager(registry, hostVersion, side, logger, REGISTRATIONS);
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

    /** Read-only staged declarations for Loader adapters; class loading remains Loader-owned. */
    public static List<ExtensionRegistrar.Registration<?>> registrations(String extensionId) {
        return REGISTRATIONS.registrations(extensionId);
    }

    public static List<ExtensionRegistrar.Registration<?>> registrationsSnapshot() {
        return REGISTRATIONS.allRegistrations();
    }

    public static synchronized List<RegistrationFailure> registrationFailures() {
        return Collections.unmodifiableList(new ArrayList<RegistrationFailure>(REGISTRATION_FAILURES));
    }

    /** Called by a target shutdown hook to close extensions and release their owned registrations/resources. */
    public static synchronized void shutdown() {
        ExtensionManager current = manager;
        if (current != null) current.shutdown();
    }

    public static synchronized void reload() {
        ExtensionManager current = manager;
        if (current != null) current.reload();
    }

    static ExtensionManager managerForTests() { return manager; }
    static synchronized void clearForTests() {
        if (manager != null) manager.shutdown();
        REGISTRATIONS.close();
        REGISTRATIONS = new ExtensionRegistrationRegistry();
        PENDING.clear();
        REGISTRATION_FAILURES.clear();
        manager = null;
    }

    public static final class RegistrationFailure {
        private final String extensionId;
        private final String message;
        private final Throwable failure;
        private RegistrationFailure(String extensionId, String message, Throwable failure) {
            this.extensionId = extensionId;
            this.message = message;
            this.failure = failure;
        }
        public String extensionId() { return extensionId; }
        public String message() { return message; }
        public Throwable failure() { return failure; }
    }
}
