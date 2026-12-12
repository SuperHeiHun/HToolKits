package com.heihun.toolkits.config.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Validated immutable values for a schema; backend-specific unknown fields remain backend-owned. */
public final class ConfigSnapshot {
    private final ConfigSchema schema;
    private final Map<String, Object> values;

    ConfigSnapshot(ConfigSchema schema, Map<String, ?> source) {
        if (schema == null || source == null) throw new IllegalArgumentException("Schema and config values are required");
        this.schema = schema;
        Map<String, Object> copy = new LinkedHashMap<String, Object>();
        for (ConfigKey<?> key : schema.keys()) {
            Object candidate = source.containsKey(key.id()) ? source.get(key.id()) : key.defaultValue();
            copy.put(key.id(), validate(key, candidate));
        }
        this.values = Collections.unmodifiableMap(copy);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object validate(ConfigKey key, Object value) { return key.validate(value); }

    public ConfigSchema schema() { return schema; }
    public Map<String, Object> values() { return values; }

    public <T> T get(ConfigKey<T> key) {
        if (schema.key(key.id()) != key) throw new IllegalArgumentException("Config key is not in this schema: " + key.id());
        return key.type().cast(values.get(key.id()));
    }
}
