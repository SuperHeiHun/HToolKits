package com.heihun.toolkits.extension;

/** Experimental entrypoint implemented by a normally Loader-discovered extension Mod. */
public interface HtkExtension {
    ExtensionDescriptor descriptor();
    void initialize(ExtensionContext context) throws Exception;
    default void reload(ExtensionContext context) throws Exception { }
    default void shutdown(ExtensionContext context) throws Exception { }
}
