package com.heihun.toolkits.config.core;

import java.util.Map;

/** Existing file stores adapt to this interface; the core does not choose paths or formats. */
public interface ConfigBackend {
    Map<String, ?> read() throws Exception;
    void write(ConfigSnapshot snapshot) throws Exception;
}
