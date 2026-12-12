package com.heihun.toolkits.config.core;

import java.util.LinkedHashMap;
import java.util.Map;

/** Detached edit session. Invalid snapshots never reach a backend. */
public final class ConfigDraft {
    private final ConfigSchema schema;
    private final Map<String, Object> values;

    public ConfigDraft(ConfigSnapshot snapshot) {
        if (snapshot == null) throw new IllegalArgumentException("Config snapshot is required");
        schema = snapshot.schema();
        values = new LinkedHashMap<String, Object>(snapshot.values());
    }

    public <T> T get(ConfigKey<T> key) {
        requireMember(key);
        return key.type().cast(values.get(key.id()));
    }

    public <T> void set(ConfigKey<T> key, T value) {
        requireMember(key);
        values.put(key.id(), key.validate(value));
    }

    public ConfigSnapshot validate() { return new ConfigSnapshot(schema, values); }

    private void requireMember(ConfigKey<?> key) {
        if (key == null || schema.key(key.id()) != key)
            throw new IllegalArgumentException("Config key is not in this schema");
    }
}
