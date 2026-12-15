package com.heihun.toolkits.particles;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

/** Client-only preferences, independent of registries, loaders and YACL. Missing mod IDs are retained. */
public final class EffectParticleSettings {
    public static final String FILE_NAME = "htoolkits-effect-particles.properties";
    public static final Values DEFAULTS = new Values(true, Collections.<String>emptySet());
    private final Path file;
    private Properties properties = new Properties();
    private Values values = DEFAULTS;

    public EffectParticleSettings(Path file) { this.file = file; }
    public Values values() { return values; }

    public void load() throws IOException {
        if (!Files.exists(file)) { apply(DEFAULTS); return; }
        Properties loaded = new Properties();
        try (InputStream input = Files.newInputStream(file)) { loaded.load(input); }
        String enabled = loaded.getProperty("enabled", "true").trim();
        if (!"true".equalsIgnoreCase(enabled) && !"false".equalsIgnoreCase(enabled))
            throw new IllegalArgumentException("Effect particles enabled must be true/false");
        Set<String> ids = new LinkedHashSet<>();
        for (String id : loaded.getProperty("hiddenEffects", "").split(",")) {
            if (!id.trim().isEmpty()) ids.add(normalizeId(id));
        }
        Values next = new Values(Boolean.parseBoolean(enabled), ids);
        properties = loaded;
        values = next;
    }

    public void apply(Values next) throws IOException {
        if (next == null) throw new IllegalArgumentException("Effect particle settings required");
        Properties saved = new Properties();
        saved.putAll(properties);
        saved.setProperty("enabled", Boolean.toString(next.enabled));
        saved.setProperty("hiddenEffects", String.join(",", next.hiddenEffects));
        Path absolute = file.toAbsolutePath();
        Files.createDirectories(absolute.getParent());
        Path temporary = Files.createTempFile(absolute.getParent(), "htoolkits-effect-particles-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporary)) {
                saved.store(output, "HToolKits local-player effect particle settings; registry IDs, not particle IDs");
            }
            try { Files.move(temporary, absolute, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException ignored) { Files.move(temporary, absolute, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temporary); }
        properties = saved;
        values = next;
    }

    public static String normalizeId(String id) {
        if (id == null) throw new IllegalArgumentException("Effect registry ID required");
        String normalized = id.trim().toLowerCase(Locale.ROOT);
        if (!normalized.matches("[a-z0-9_.-]+:[a-z0-9/._-]+"))
            throw new IllegalArgumentException("Use an effect registry ID: namespace:path");
        return normalized;
    }

    public static final class Values {
        public final boolean enabled;
        public final Set<String> hiddenEffects;

        public Values(boolean enabled, Collection<String> hiddenEffects) {
            if (hiddenEffects == null) throw new IllegalArgumentException("Hidden effect IDs required");
            Set<String> copy = new TreeSet<>();
            for (String id : hiddenEffects) copy.add(normalizeId(id));
            this.enabled = enabled;
            this.hiddenEffects = Collections.unmodifiableSet(copy);
        }

        public boolean hides(String id) { return enabled && id != null && hiddenEffects.contains(id); }
    }

    public static final class Draft {
        public boolean enabled;
        private final Set<String> hiddenEffects;
        public Draft(Values values) {
            enabled = values.enabled;
            hiddenEffects = new LinkedHashSet<>(values.hiddenEffects);
        }
        public boolean hidden(String id) { return hiddenEffects.contains(normalizeId(id)); }
        public void setAllHidden(Collection<String> ids, boolean hidden) {
            for (String id : ids) setHidden(id, hidden);
            if (hidden) enabled = true;
        }
        public void setHidden(String id, boolean hidden) {
            String normalized = normalizeId(id);
            if (hidden) hiddenEffects.add(normalized);
            else hiddenEffects.remove(normalized);
        }
        public Values validated() { return new Values(enabled, hiddenEffects); }
    }
}
