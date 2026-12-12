package com.heihun.toolkits.config.core;

/** Transaction coordinator for an existing backend and an immutable key schema. */
public final class ConfigManager {
    private final ConfigSchema schema;
    private final ConfigBackend backend;
    private ConfigSnapshot current;

    public ConfigManager(ConfigSchema schema, ConfigBackend backend) {
        if (schema == null || backend == null) throw new IllegalArgumentException("Schema and backend are required");
        this.schema = schema;
        this.backend = backend;
    }

    public synchronized ConfigSnapshot load() throws Exception {
        ConfigSnapshot loaded = new ConfigSnapshot(schema, backend.read());
        current = loaded;
        return loaded;
    }

    public synchronized ConfigSnapshot current() {
        if (current == null) throw new IllegalStateException("Configuration has not been loaded");
        return current;
    }

    public synchronized ConfigDraft draft() { return new ConfigDraft(current()); }

    public synchronized ConfigSnapshot commit(ConfigDraft draft) throws Exception {
        if (draft == null) throw new IllegalArgumentException("Config draft is required");
        ConfigSnapshot candidate = draft.validate();
        if (candidate.schema() != schema) throw new IllegalArgumentException("Config draft uses another schema");
        backend.write(candidate);
        current = candidate;
        return candidate;
    }
}
