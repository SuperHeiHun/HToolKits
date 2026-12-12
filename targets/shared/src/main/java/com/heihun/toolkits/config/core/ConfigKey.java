package com.heihun.toolkits.config.core;

import java.util.regex.Pattern;

/** Immutable typed key. IDs remain internal and never determine a file path. */
public final class ConfigKey<T> {
    private static final Pattern ID = Pattern.compile("htk:[a-z0-9][a-z0-9_.-]*\\.[a-z0-9][a-z0-9_.-]*");
    private final String id;
    private final Class<T> type;
    private final T defaultValue;
    private final ConfigValidator<T> validator;

    public ConfigKey(String id, Class<T> type, T defaultValue, ConfigValidator<T> validator) {
        if (id == null || !ID.matcher(id).matches()) throw new IllegalArgumentException("Invalid config key ID: " + id);
        if (type == null || defaultValue == null || validator == null)
            throw new IllegalArgumentException("Config key type, default and validator are required");
        if (!type.isInstance(defaultValue) || !validator.isValid(defaultValue))
            throw new IllegalArgumentException("Invalid default for config key " + id);
        this.id = id;
        this.type = type;
        this.defaultValue = defaultValue;
        this.validator = validator;
    }

    public static <T> ConfigKey<T> of(String id, Class<T> type, T defaultValue) {
        return new ConfigKey<T>(id, type, defaultValue, value -> true);
    }

    public String id() { return id; }
    public Class<T> type() { return type; }
    public T defaultValue() { return defaultValue; }

    public T validate(Object candidate) {
        if (!type.isInstance(candidate) || !validator.isValid(type.cast(candidate)))
            throw new IllegalArgumentException("Invalid value for config key " + id);
        return type.cast(candidate);
    }
}
