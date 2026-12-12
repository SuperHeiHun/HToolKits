package com.heihun.toolkits.tabtps;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Server-controlled telemetry policy. There is deliberately no client-to-server settings packet. */
public final class ServerTpsSettings {
    public boolean enabled = true;
    public boolean operatorOnly;
    public boolean shareMemory = true;
    public boolean shareCpu = true;

    public void load(Path file) {
        Properties values = new Properties();
        try {
            if (Files.isRegularFile(file)) {
                try (InputStream in = Files.newInputStream(file)) { values.load(in); }
            }
            enabled = read(values, "enabled", true);
            operatorOnly = read(values, "operatorOnly", false);
            shareMemory = read(values, "shareMemory", true);
            shareCpu = read(values, "shareCpu", true);
            if (!Files.exists(file)) {
                Files.createDirectories(file.toAbsolutePath().getParent());
                try (OutputStream out = Files.newOutputStream(file)) {
                    values.store(out, "HToolKits TabTPS server policy. Reload with /htktps reload (OP level 2).");
                }
            }
        } catch (IOException | IllegalArgumentException error) {
            // A broken policy file must not accidentally make private metrics public.
            enabled = false;
            operatorOnly = true;
            shareMemory = false;
            shareCpu = false;
            Logger.getLogger("HToolKits.TabTPS").log(Level.WARNING, "Could not load TabTPS server settings", error);
        }
    }

    private static boolean read(Properties properties, String key, boolean fallback) {
        properties.putIfAbsent(key, Boolean.toString(fallback));
        String value = properties.getProperty(key);
        if ("true".equalsIgnoreCase(value)) return true;
        if ("false".equalsIgnoreCase(value)) return false;
        throw new IllegalArgumentException("Invalid boolean policy value for " + key);
    }
}
