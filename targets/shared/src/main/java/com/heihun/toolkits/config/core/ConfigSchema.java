package com.heihun.toolkits.config.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Immutable set of typed configuration keys. */
public final class ConfigSchema {
    private final Map<String, ConfigKey<?>> keys;

    private ConfigSchema(Map<String, ConfigKey<?>> keys) {
        this.keys = Collections.unmodifiableMap(new LinkedHashMap<String, ConfigKey<?>>(keys));
    }

    public static Builder builder() { return new Builder(); }
    public ConfigKey<?> key(String id) { return keys.get(id); }
    public List<ConfigKey<?>> keys() { return Collections.unmodifiableList(new ArrayList<ConfigKey<?>>(keys.values())); }

    public static final class Builder {
        private final Map<String, ConfigKey<?>> keys = new LinkedHashMap<String, ConfigKey<?>>();
        private boolean built;

        public synchronized Builder add(ConfigKey<?> key) {
            if (built) throw new IllegalStateException("Config schema is already built");
            if (key == null) throw new IllegalArgumentException("Config key is required");
            if (keys.putIfAbsent(key.id(), key) != null) throw new IllegalArgumentException("Duplicate config key: " + key.id());
            return this;
        }

        public synchronized ConfigSchema build() {
            if (built) throw new IllegalStateException("Config schema is already built");
            built = true;
            return new ConfigSchema(keys);
        }
    }
}
