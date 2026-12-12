package com.heihun.toolkits.module;

/** Whether a module can be safely stopped after Loader bootstrap. */
public enum ModuleLifecycle {
    RUNTIME,
    STARTUP_ONLY
}
