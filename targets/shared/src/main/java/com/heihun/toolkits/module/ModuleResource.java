package com.heihun.toolkits.module;

/** A best-effort cleanup handle for a Loader registration owned by a runtime module. */
public interface ModuleResource {
    void close() throws Exception;
}
