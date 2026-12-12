package com.heihun.toolkits.extension;

import java.util.List;

/** Narrow registration surface; target adapters may consume immutable snapshots without exposing managers. */
public interface ExtensionRegistrar {
    AutoCloseable registerModule(String extensionId, ExtensionModule module);
    AutoCloseable registerConfig(String extensionId, ExtensionConfig config);
    AutoCloseable registerEvent(String extensionId, ExtensionEvent event);
    AutoCloseable registerCommand(String extensionId, ExtensionCommand command);
    List<Registration<?>> registrations(String extensionId);

    final class Registration<T> {
        private final String extensionId;
        private final String id;
        private final T value;
        Registration(String extensionId, String id, T value) {
            this.extensionId = extensionId;
            this.id = id;
            this.value = value;
        }
        public String extensionId() { return extensionId; }
        public String id() { return id; }
        public T value() { return value; }
    }
}
