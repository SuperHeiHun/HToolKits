package com.heihun.toolkits.tabtps;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class TpsSettings {
    public enum Display { TAB, BOSSBAR, ACTIONBAR }
    private static final List<String> MODULES = Arrays.asList("tps", "mspt", "ping", "memory", "cpu", "players");
    private final Properties properties = new Properties();
    private final EnumMap<Display, Boolean> enabled = new EnumMap<>(Display.class);
    private final Path file;

    public TpsSettings(Path file) {
        this.file = file;
        reload();
    }

    public void reload() {
        properties.clear();
        boolean loaded = true;
        if (Files.isRegularFile(file)) {
            try (InputStream in = Files.newInputStream(file)) { properties.load(in); }
            catch (IOException | IllegalArgumentException error) { loaded = false; warn(error); }
        }
        for (Display display : Display.values()) {
            String key = display.name().toLowerCase(Locale.ROOT);
            enabled.put(display, Boolean.parseBoolean(properties.getProperty(key + ".enabled", "false")));
            properties.putIfAbsent(key + ".enabled", "false");
            properties.putIfAbsent(key + ".modules", "tps,mspt,ping");
        }
        properties.putIfAbsent("separator", " | ");
        properties.putIfAbsent("bossbar.fill", "MSPT");
        properties.putIfAbsent("color.good", "a");
        properties.putIfAbsent("color.medium", "6");
        properties.putIfAbsent("color.low", "c");
        boolean addedSourceSetting = properties.putIfAbsent("source.enabled", "true") == null;
        // Add the new option to existing readable configurations without replacing broken files.
        if (!Files.exists(file) || (loaded && addedSourceSetting)) save();
    }

    public boolean enabled(Display display) { return enabled.get(display); }

    public boolean sourceEnabled() {
        // Only an explicit opt-out hides the distinction between measured and estimated data.
        return !"false".equalsIgnoreCase(properties.getProperty("source.enabled", "true").trim());
    }

    public void setSourceEnabled(boolean value) {
        properties.setProperty("source.enabled", Boolean.toString(value));
        save();
    }

    /** Detached values for an editor: changing the copy must not change the live HUD or the file. */
    public Properties snapshot() {
        Properties copy = new Properties();
        copy.putAll(properties);
        return copy;
    }

    /** Apply a saved editor draft without dropping unrelated/custom properties. */
    public void apply(Properties values) {
        try {
            applyChecked(values);
        } catch (IOException error) {
            warn(error);
        }
    }

    /** Apply a detached snapshot and surface persistence failures to a transaction coordinator. */
    public void applyChecked(Properties values) throws IOException {
        Properties candidate = new Properties();
        candidate.putAll(properties);
        candidate.putAll(values);
        EnumMap<Display, Boolean> candidateEnabled = new EnumMap<>(Display.class);
        for (Display display : Display.values()) {
            candidateEnabled.put(display, Boolean.parseBoolean(candidate.getProperty(display.name().toLowerCase(Locale.ROOT) + ".enabled", "false")));
        }
        // Persist the candidate before changing the live snapshot. A failed move/write
        // therefore cannot leave the HUD in a state different from its file.
        saveChecked(candidate);
        properties.clear();
        properties.putAll(candidate);
        enabled.clear();
        enabled.putAll(candidateEnabled);
    }

    public void setEnabled(Display display, boolean value) {
        enabled.put(display, value);
        properties.setProperty(display.name().toLowerCase(Locale.ROOT) + ".enabled", Boolean.toString(value));
        save();
    }

    public List<String> modules(Display display) {
        List<String> modules = new ArrayList<>();
        String configured = properties.getProperty(display.name().toLowerCase(Locale.ROOT) + ".modules", "tps,mspt,ping");
        for (String module : configured.toLowerCase(Locale.ROOT).split(",")) {
            String name = module.trim();
            if (MODULES.contains(name) && !modules.contains(name)) modules.add(name);
        }
        return modules;
    }

    public String separator() {
        String separator = properties.getProperty("separator", " | ");
        return separator.length() <= 64 ? separator : " | ";
    }

    public char color(String performance) {
        String value = properties.getProperty("color." + performance, "a").toLowerCase(Locale.ROOT);
        return value.length() == 1 && "0123456789abcdef".indexOf(value.charAt(0)) >= 0 ? value.charAt(0) : '7';
    }

    public float bossProgress(MetricsSample sample) {
        String mode = properties.getProperty("bossbar.fill", "MSPT").toUpperCase(Locale.ROOT);
        double value = mode.contains("MSPT") && sample.tickTimes(0).average >= 0
                ? sample.tickTimes(0).average / 50.0D : Math.max(0, sample.tps(0)) / 20.0D;
        value = Math.max(0, Math.min(1, value));
        return (float) (mode.startsWith("REVERSE_") ? 1 - value : value);
    }

    private void saveChecked() throws IOException {
        saveChecked(properties);
    }

    private void saveChecked(Properties values) throws IOException {
        Path temporary = null;
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            temporary = Files.createTempFile(file.toAbsolutePath().getParent(), "tabtps-", ".tmp");
            try (OutputStream out = Files.newOutputStream(temporary)) {
                values.store(out, "HToolKits TabTPS client. Modules: tps,mspt,ping,memory,cpu,players. Updates once per second."
                        + "\nsource.enabled: show source labels [S] (server measured) / [C] (client estimated). Default: true.");
            }
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            if (temporary != null) {
                Files.deleteIfExists(temporary);
            }
        }
    }

    private void save() {
        try {
            saveChecked();
        } catch (IOException error) {
            warn(error);
        }
    }

    private static void warn(Exception error) {
        Logger.getLogger("HToolKits.TabTPS").log(Level.WARNING, "Could not read/write TabTPS client settings", error);
    }
}
