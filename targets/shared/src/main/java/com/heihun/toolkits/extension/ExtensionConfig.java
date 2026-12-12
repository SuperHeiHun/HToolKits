package com.heihun.toolkits.extension;

import java.util.Map;

/** Loader-neutral configuration contribution; target adapters decide persistence and UI. */
public interface ExtensionConfig {
    String id();
    Map<String, String> defaults();
}
