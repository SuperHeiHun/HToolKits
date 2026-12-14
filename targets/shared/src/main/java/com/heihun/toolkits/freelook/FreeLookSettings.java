package com.heihun.toolkits.freelook;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import com.heihun.toolkits.config.core.ConfigBackend;
import com.heihun.toolkits.config.core.ConfigDraft;
import com.heihun.toolkits.config.core.ConfigKey;
import com.heihun.toolkits.config.core.ConfigKeys;
import com.heihun.toolkits.config.core.ConfigManager;
import com.heihun.toolkits.config.core.ConfigSchema;
import com.heihun.toolkits.config.core.ConfigSnapshot;

/** Loader/YACL-independent settings. Bad files and unknown keys are preserved, edits use detached drafts. */
public final class FreeLookSettings {
    public static final double MIN_DISTANCE = ConfigKeys.MIN_FREELOOK_DISTANCE, MAX_DISTANCE = ConfigKeys.MAX_FREELOOK_DISTANCE;
    public static final double MIN_SENSITIVITY = ConfigKeys.MIN_FREELOOK_SENSITIVITY, MAX_SENSITIVITY = ConfigKeys.MAX_FREELOOK_SENSITIVITY;
    public static final Values DEFAULTS = new Values(true, ConfigKeys.DEFAULT_FREELOOK_DISTANCE, ConfigKeys.DEFAULT_FREELOOK_SENSITIVITY);
    private static final ConfigKey<Boolean> CONFIG_ENABLED = ConfigKeys.FREELOOK_ENABLED;
    private static final ConfigKey<Boolean> COLLISION = ConfigKey.of("htk:freelook.collision", Boolean.class, false);
    private static final ConfigKey<Double> CONFIG_DISTANCE = ConfigKeys.FREELOOK_DISTANCE;
    private static final ConfigKey<Double> CONFIG_SENSITIVITY = ConfigKeys.FREELOOK_SENSITIVITY;
    private static final ConfigSchema CONFIG_SCHEMA = ConfigSchema.builder().add(CONFIG_ENABLED)
            .add(CONFIG_DISTANCE).add(CONFIG_SENSITIVITY).add(COLLISION).build();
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
        String collision = loaded.getProperty("collision", "false").trim();
        if (!"true".equalsIgnoreCase(collision) && !"false".equalsIgnoreCase(collision))
            throw new IllegalArgumentException("FreeLook collision must be true/false");
        Values next = new Values(Boolean.parseBoolean(enabled),
                Double.parseDouble(loaded.getProperty("cameraDistance", "4").trim()),
                Double.parseDouble(loaded.getProperty("sensitivity", "1").trim()), Boolean.parseBoolean(collision));
        properties = loaded; values = next;
    }

    public void apply(Values next) throws IOException {
        if (next == null) throw new IllegalArgumentException("FreeLook settings required");
        ConfigManager manager = new ConfigManager(CONFIG_SCHEMA, new ConfigBackend() {
            @Override public java.util.Map<String, ?> read() {
                java.util.Map<String, Object> values = new java.util.LinkedHashMap<String, Object>();
                values.put(CONFIG_ENABLED.id(), FreeLookSettings.this.values.enabled);
                values.put(COLLISION.id(), FreeLookSettings.this.values.collision);
                values.put(CONFIG_DISTANCE.id(), FreeLookSettings.this.values.distance);
                values.put(CONFIG_SENSITIVITY.id(), FreeLookSettings.this.values.sensitivity);
                return values;
            }

            @Override public void write(ConfigSnapshot snapshot) throws IOException {
                applyStored(new Values(snapshot.get(CONFIG_ENABLED), snapshot.get(CONFIG_DISTANCE), snapshot.get(CONFIG_SENSITIVITY), snapshot.get(COLLISION)));
            }
        });
        try {
            manager.load();
            ConfigDraft draft = manager.draft();
            draft.set(CONFIG_ENABLED, next.enabled);
            draft.set(COLLISION, next.collision);
            draft.set(CONFIG_DISTANCE, next.distance);
            draft.set(CONFIG_SENSITIVITY, next.sensitivity);
            manager.commit(draft);
        } catch (IOException error) {
            throw error;
        } catch (RuntimeException error) {
            throw error;
        } catch (Exception error) {
            throw new IOException("Could not commit FreeLook configuration", error);
        }
    }

    private void applyStored(Values next) throws IOException {
        Properties saved = new Properties(); saved.putAll(properties);
        saved.setProperty("enabled", Boolean.toString(next.enabled));
        saved.setProperty("collision", Boolean.toString(next.collision));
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
        public final boolean collision;
        public final double distance, sensitivity;
        public Values(boolean enabled, double distance, double sensitivity) {
            this(enabled, distance, sensitivity, false);
        }
        public Values(boolean enabled, double distance, double sensitivity, boolean collision) {
            this.collision = collision;
            if (!Double.isFinite(distance) || distance < MIN_DISTANCE || distance > MAX_DISTANCE)
                throw new IllegalArgumentException("FreeLook camera distance must be between 0.5 and 16");
            if (!Double.isFinite(sensitivity) || sensitivity < MIN_SENSITIVITY || sensitivity > MAX_SENSITIVITY)
                throw new IllegalArgumentException("FreeLook sensitivity must be between 0.05 and 5");
            this.enabled = enabled; this.distance = distance; this.sensitivity = sensitivity;
        }
    }

    public static final class Draft {
        public boolean enabled;
        public boolean collision;
        public double distance, sensitivity;
        public Draft(Values values) { reset(values); }
        public void reset(Values values) { enabled = values.enabled; distance = values.distance; sensitivity = values.sensitivity; collision = values.collision; }
        public Values validated() { return new Values(enabled, distance, sensitivity, collision); }
    }
}
