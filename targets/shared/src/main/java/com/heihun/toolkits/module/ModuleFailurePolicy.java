package com.heihun.toolkits.module;

/** Failure isolation policy; protection modules must fail closed at bootstrap. */
public enum ModuleFailurePolicy {
    ISOLATABLE,
    PROTECTION_CRITICAL
}
