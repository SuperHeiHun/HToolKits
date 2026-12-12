package com.heihun.toolkits.antiboom;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Detached editor draft over the parsed AntiBoom configuration. Reads do not
 * touch live settings; {@link #apply()} validates the whole snapshot, rewrites
 * config/antiboom.yml and swaps the live settings in one step.
 */
public final class AntiBoomDraft {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.AntiBoom");
    private final Map<String, Object> values;

    public AntiBoomDraft(ExplosionSettings settings) {
        values = settings.editableCopy();
    }

    public boolean bool(String path, boolean fallback) {
        Object value = get(path);
        return value instanceof Boolean ? (Boolean) value : fallback;
    }

    public void setBool(String path, boolean value) {
        set(path, Boolean.valueOf(value));
    }

    /** Absent entities section means the built-in default list (true); present section means explicit values. */
    public boolean entity(String category, String name) {
        Object entities = get(category + ".entities");
        if (!(entities instanceof Map)) return true;
        Object value = ((Map<?, ?>) entities).get(name);
        return value instanceof Boolean && (Boolean) value;
    }

    public void setEntity(String category, String name, boolean value) {
        Object entities = get(category + ".entities");
        if (!(entities instanceof Map)) {
            entities = new LinkedHashMap<String, Object>();
            set(category + ".entities", entities);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) entities;
        map.put(name, Boolean.valueOf(value));
    }

    /** Same fallbacks as ExplosionSettings: creeper/ghast allow, dragon/sulfur-cube protect. */
    public ProtectionMode mode(String source) {
        ProtectionMode fallback = source.equals("creeper") || source.equals("ghast-fireball")
                ? ProtectionMode.ALLOW : ProtectionMode.PROTECT;
        return ProtectionMode.parse(get("explosions." + source), fallback, LOGGER, "explosions." + source);
    }

    public void setMode(String source, ProtectionMode mode) {
        set("explosions." + source, mode.name().toLowerCase(Locale.ROOT));
    }

    /** Validates and saves; unknown keys and xyz-regions are preserved as-is. */
    public void apply() {
        AntiBoomStore.apply(values);
    }

    /** Raw draft values, e.g. for tests writing via AntiBoomStore.apply(path, values). */
    public Map<String, Object> snapshot() {
        return values;
    }

    private Object get(String path) {
        Object current = values;
        for (String part : path.split("\\.")) {
            if (!(current instanceof Map)) return null;
            current = ((Map<?, ?>) current).get(part);
        }
        return current;
    }

    @SuppressWarnings("unchecked")
    private void set(String path, Object value) {
        String[] parts = path.split("\\.");
        Object current = values;
        for (int i = 0; i < parts.length - 1; i++) {
            Object next = current instanceof Map ? ((Map<?, ?>) current).get(parts[i]) : null;
            if (!(next instanceof Map)) {
                next = new LinkedHashMap<String, Object>();
                ((Map<String, Object>) current).put(parts[i], next);
            }
            current = next;
        }
        if (current instanceof Map) ((Map<String, Object>) current).put(parts[parts.length - 1], value);
    }
}
