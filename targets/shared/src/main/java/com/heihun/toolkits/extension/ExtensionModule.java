package com.heihun.toolkits.extension;

/** Declarative extension-owned module entrypoint managed with its parent extension. */
public interface ExtensionModule {
    String id();
    void initialize(ExtensionContext context) throws Exception;
    default void reload(ExtensionContext context) throws Exception { }
    default void shutdown(ExtensionContext context) throws Exception { }
}
