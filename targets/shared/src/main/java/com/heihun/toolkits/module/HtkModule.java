package com.heihun.toolkits.module;

/** A Loader-independent unit of HToolKits lifecycle ownership. */
public interface HtkModule {
    ModuleDescriptor descriptor();

    void initialize(ModuleContext context) throws Exception;

    default void reload(ModuleContext context) throws Exception { }

    default void shutdown(ModuleContext context) throws Exception { }
}
