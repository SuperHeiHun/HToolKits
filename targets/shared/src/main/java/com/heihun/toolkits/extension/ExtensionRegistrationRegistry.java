package com.heihun.toolkits.extension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** In-memory staging registry for extension contributions, not a Loader replacement. */
public final class ExtensionRegistrationRegistry implements ExtensionRegistrar {
    private static final Pattern ID = Pattern.compile("[a-z0-9][a-z0-9_.-]*");
    private final Map<String, List<Registration<?>>> byExtension = new LinkedHashMap<String, List<Registration<?>>>();
    private boolean closed;

    @Override public synchronized AutoCloseable registerModule(String extensionId, ExtensionModule value) {
        if (value == null) throw new IllegalArgumentException("Extension module is required");
        return add(extensionId, value.id(), "module", value);
    }
    @Override public synchronized AutoCloseable registerConfig(String extensionId, ExtensionConfig value) {
        if (value == null) throw new IllegalArgumentException("Extension config is required");
        return add(extensionId, value.id(), "config", value);
    }
    @Override public synchronized AutoCloseable registerEvent(String extensionId, ExtensionEvent value) {
        if (value == null || value.eventType() == null) throw new IllegalArgumentException("Extension event and event type are required");
        return add(extensionId, value.id(), "event", value);
    }
    @Override public synchronized AutoCloseable registerCommand(String extensionId, ExtensionCommand value) {
        if (value == null || value.usage() == null) throw new IllegalArgumentException("Extension command and usage are required");
        return add(extensionId, value.id(), "command", value);
    }

    private AutoCloseable add(String extensionId, String id, String category, Object value) {
        if (closed) throw new IllegalStateException("Extension registrations are closed");
        if (extensionId == null || !extensionId.matches("htkext:[a-z0-9][a-z0-9_.-]*")
                || id == null || !ID.matcher(id).matches()) throw new IllegalArgumentException("Invalid extension contribution identity");
        List<Registration<?>> registrations = byExtension.get(extensionId);
        if (registrations == null) {
            registrations = new ArrayList<Registration<?>>();
            byExtension.put(extensionId, registrations);
        }
        for (Registration<?> registration : registrations)
            if (registration.id().equals(id) && category(registration.value()).equals(category))
                throw new IllegalArgumentException("Duplicate extension contribution: " + extensionId + "/" + id);
        final Registration<Object> registration = new Registration<Object>(extensionId, id, value);
        registrations.add(registration);
        return new AutoCloseable() {
            private boolean removed;
            @Override public void close() {
                synchronized (ExtensionRegistrationRegistry.this) {
                    if (removed) return;
                    removed = true;
                    List<Registration<?>> current = byExtension.get(registration.extensionId());
                    if (current != null) {
                        current.remove(registration);
                        if (current.isEmpty()) byExtension.remove(registration.extensionId());
                    }
                }
            }
        };
    }

    private static String category(Object value) {
        if (value instanceof ExtensionModule) return "module";
        if (value instanceof ExtensionConfig) return "config";
        if (value instanceof ExtensionEvent) return "event";
        if (value instanceof ExtensionCommand) return "command";
        throw new IllegalArgumentException("Unsupported extension contribution type");
    }

    @Override public synchronized List<Registration<?>> registrations(String extensionId) {
        List<Registration<?>> current = byExtension.get(extensionId);
        if (current == null) return Collections.emptyList();
        return Collections.unmodifiableList(new ArrayList<Registration<?>>(current));
    }

    public synchronized List<Registration<?>> allRegistrations() {
        List<Registration<?>> result = new ArrayList<Registration<?>>();
        for (List<Registration<?>> values : byExtension.values()) result.addAll(values);
        return Collections.unmodifiableList(result);
    }

    public synchronized void close() {
        closed = true;
        byExtension.clear();
    }
}
