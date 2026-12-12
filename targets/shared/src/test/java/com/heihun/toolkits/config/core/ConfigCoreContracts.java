package com.heihun.toolkits.config.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Pure-Java config-core contracts shared by all three Target test suites. */
public final class ConfigCoreContracts {
    private ConfigCoreContracts() { }
    private static void check(boolean value) { if (!value) throw new AssertionError("Config core contract failed"); }
    private static void rejects(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); } catch (Throwable error) {
            if (type.isInstance(error)) return;
            throw new AssertionError("Expected " + type.getName() + ", got " + error, error);
        }
        throw new AssertionError("Expected " + type.getName());
    }

    private static final ConfigKey<Boolean> ENABLED = ConfigKey.of("htk:test.enabled", Boolean.class, true);
    private static final ConfigKey<Double> VALUE = new ConfigKey<Double>("htk:test.value", Double.class, 2D,
            value -> Double.isFinite(value) && value >= 0D && value <= 10D);
    private static final ConfigSchema SCHEMA = ConfigSchema.builder().add(ENABLED).add(VALUE).build();

    public static void validatesTypedKeysAndImmutableSchema() {
        rejects(IllegalArgumentException.class, () -> ConfigKey.of("not-an-id", Boolean.class, Boolean.TRUE));
        rejects(IllegalArgumentException.class, () -> new ConfigKey<Double>("htk:test.invalid", Double.class,
                Double.NaN, value -> Double.isFinite(value)));
        ConfigSchema.Builder builder = ConfigSchema.builder().add(ENABLED);
        rejects(IllegalArgumentException.class, () -> builder.add(ENABLED));
        ConfigSchema built = builder.build();
        rejects(IllegalStateException.class, () -> builder.add(VALUE));
        check(built.keys().size() == 1 && built.key(ENABLED.id()) == ENABLED);
    }

    public static void defaultsAndDetachedDraftDoNotWriteUntilCommit() throws Exception {
        MemoryBackend backend = new MemoryBackend();
        ConfigManager manager = new ConfigManager(SCHEMA, backend);
        ConfigSnapshot loaded = manager.load();
        check(loaded.get(ENABLED));
        check(loaded.get(VALUE) == 2D);
        ConfigDraft draft = manager.draft();
        draft.set(ENABLED, false);
        draft.set(VALUE, 8D);
        check(manager.current().get(ENABLED));
        check(backend.writes == 0);
        ConfigSnapshot saved = manager.commit(draft);
        check(!saved.get(ENABLED) && saved.get(VALUE) == 8D);
        check(backend.writes == 1 && Boolean.FALSE.equals(backend.values.get(ENABLED.id())));
    }

    public static void rejectsInvalidValuesBeforeAnyBackendWrite() throws Exception {
        MemoryBackend backend = new MemoryBackend();
        ConfigManager manager = new ConfigManager(SCHEMA, backend);
        manager.load();
        ConfigDraft draft = manager.draft();
        rejects(IllegalArgumentException.class, () -> draft.set(VALUE, Double.NaN));
        rejects(IllegalArgumentException.class, () -> draft.set(VALUE, 10.1D));
        check(backend.writes == 0 && manager.current().get(VALUE) == 2D);
    }

    public static void preservesBackendUnknownValuesOnCommit() throws Exception {
        MemoryBackend backend = new MemoryBackend();
        backend.values.put("custom.future.key", "preserve");
        ConfigManager manager = new ConfigManager(SCHEMA, backend);
        manager.load();
        ConfigDraft draft = manager.draft();
        draft.set(VALUE, 3D);
        manager.commit(draft);
        check("preserve".equals(backend.values.get("custom.future.key")));
        check(backend.values.size() == 3);
    }

    public static void failedBackendWriteDoesNotSwapLiveSnapshot() throws Exception {
        MemoryBackend backend = new MemoryBackend();
        ConfigManager manager = new ConfigManager(SCHEMA, backend);
        manager.load();
        ConfigDraft draft = manager.draft();
        draft.set(VALUE, 9D);
        backend.failWrite = true;
        try { manager.commit(draft); throw new AssertionError("Expected backend write failure"); }
        catch (IllegalStateException expected) { }
        check(manager.current().get(VALUE) == 2D);
    }

    public static void failedTabTpsPersistenceDoesNotSwapLiveSnapshot() throws Exception {
        java.nio.file.Path directory = java.nio.file.Files.createTempDirectory("htoolkits-tps-transaction-");
        try {
            java.nio.file.Files.write(directory.resolve("block-replacement"), new byte[]{1});
            com.heihun.toolkits.tabtps.TpsSettings settings = new com.heihun.toolkits.tabtps.TpsSettings(directory);
            java.util.Properties before = settings.snapshot();
            java.util.Properties candidate = settings.snapshot();
            candidate.setProperty("tab.enabled", "true");
            rejects(CheckedFailure.class, () -> {
                try { settings.applyChecked(candidate); }
                catch (java.io.IOException error) { throw new CheckedFailure(error); }
            });
            check(!settings.enabled(com.heihun.toolkits.tabtps.TpsSettings.Display.TAB));
            check(before.equals(settings.snapshot()));
        } finally {
            try (java.util.stream.Stream<java.nio.file.Path> paths = java.nio.file.Files.walk(directory)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try { java.nio.file.Files.deleteIfExists(path); } catch (java.io.IOException ignored) { }
                });
            }
        }
    }

    private static final class CheckedFailure extends RuntimeException {
        private CheckedFailure(Throwable cause) { super(cause); }
    }

    public static void rejectsDraftsFromAnotherSchema() throws Exception {
        MemoryBackend backend = new MemoryBackend();
        ConfigManager manager = new ConfigManager(SCHEMA, backend);
        manager.load();
        ConfigSchema other = ConfigSchema.builder().add(ENABLED).build();
        ConfigDraft foreign = new ConfigDraft(new ConfigSnapshot(other, Collections.<String, Object>emptyMap()));
        rejects(IllegalArgumentException.class, () -> {
            try { manager.commit(foreign); } catch (RuntimeException error) { throw error; }
            catch (Exception error) { throw new IllegalStateException(error); }
        });
        check(backend.writes == 0);
    }

    private static final class MemoryBackend implements ConfigBackend {
        private final Map<String, Object> values = new LinkedHashMap<String, Object>();
        private int writes;
        private boolean failWrite;

        @Override public Map<String, ?> read() { return new LinkedHashMap<String, Object>(values); }
        @Override public void write(ConfigSnapshot snapshot) {
            if (failWrite) throw new IllegalStateException("expected backend failure");
            Map<String, Object> next = new LinkedHashMap<String, Object>(values);
            next.putAll(snapshot.values());
            values.clear();
            values.putAll(next);
            writes++;
        }
    }
}
