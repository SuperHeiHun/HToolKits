package com.heihun.toolkits.freelook;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/** Loader/YACL-independent settings. Bad files and unknown keys are preserved, edits use detached drafts. */
public final class FreeLookSettings {
    public static final double MIN_DISTANCE = 0.5D, MAX_DISTANCE = 16D;
    public static final double MIN_SENSITIVITY = 0.05D, MAX_SENSITIVITY = 5D;
    public static final Values DEFAULTS = new Values(true, 4D, 1D);
    private final Path file;
    private Properties properties = new Properties();
    private Values values = DEFAULTS;

    public FreeLookSettings(Path file) { this.file = file; }
    public Values values() { return values; }
    public Path file() { return file; }

    public void load() throws IOException {
        if (!Files.exists(file)) { apply(DEFAULTS); return; }
        Properties loaded = new Properties();
        try (InputStream input = Files.newInputStream(file)) { loaded.load(input); }
        String enabled = loaded.getProperty("enabled", "true").trim();
        if (!"true".equalsIgnoreCase(enabled) && !"false".equalsIgnoreCase(enabled))
            throw new IllegalArgumentException("FreeLook enabled must be true/false");
        Values next = new Values(Boolean.parseBoolean(enabled),
                Double.parseDouble(loaded.getProperty("cameraDistance", "4").trim()),
                Double.parseDouble(loaded.getProperty("sensitivity", "1").trim()));
        properties = loaded; values = next;
    }

    public void apply(Values next) throws IOException {
        if (next == null) throw new IllegalArgumentException("FreeLook settings required");
        Properties saved = new Properties(); saved.putAll(properties);
        saved.setProperty("enabled", Boolean.toString(next.enabled));
        saved.setProperty("cameraDistance", Double.toString(next.distance));
        saved.setProperty("sensitivity", Double.toString(next.sensitivity));
        Path absolute = file.toAbsolutePath();
        Files.createDirectories(absolute.getParent());
        Path temporary = Files.createTempFile(absolute.getParent(), "htoolkits-freelook-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporary)) { saved.store(output, "HToolKits FreeLook client settings"); }
            try { Files.move(temporary, absolute, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException ignored) { Files.move(temporary, absolute, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temporary); }
        properties = saved; values = next;
    }

    public static final class Values {
        public final boolean enabled;
        public final double distance, sensitivity;
        public Values(boolean enabled, double distance, double sensitivity) {
            if (!Double.isFinite(distance) || distance < MIN_DISTANCE || distance > MAX_DISTANCE)
                throw new IllegalArgumentException("FreeLook camera distance must be between 0.5 and 16");
            if (!Double.isFinite(sensitivity) || sensitivity < MIN_SENSITIVITY || sensitivity > MAX_SENSITIVITY)
                throw new IllegalArgumentException("FreeLook sensitivity must be between 0.05 and 5");
            this.enabled = enabled; this.distance = distance; this.sensitivity = sensitivity;
        }
    }

    public static final class Draft {
        public boolean enabled;
        public double distance, sensitivity;
        public Draft(Values values) { reset(values); }
        public void reset(Values values) { enabled = values.enabled; distance = values.distance; sensitivity = values.sensitivity; }
        public Values validated() { return new Values(enabled, distance, sensitivity); }
    }
}
