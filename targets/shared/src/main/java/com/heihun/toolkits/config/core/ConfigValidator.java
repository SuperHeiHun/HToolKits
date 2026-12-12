package com.heihun.toolkits.config.core;

/** Loader-independent value validation for registered configuration keys. */
public interface ConfigValidator<T> {
    boolean isValid(T value);
}
