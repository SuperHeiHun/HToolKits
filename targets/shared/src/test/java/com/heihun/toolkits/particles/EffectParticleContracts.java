package com.heihun.toolkits.particles;

import com.heihun.toolkits.config.HtkSettingsCommand;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

/** Registry-independent contracts with arbitrary mod IDs. No Minecraft classes are initialized. */
public final class EffectParticleContracts {
    private EffectParticleContracts() {}

    public static void defaultsAreNoOp() {
        check(EffectParticleSettings.DEFAULTS.enabled);
        check(EffectParticleSettings.DEFAULTS.hiddenEffects.isEmpty());
        check(EffectParticleFilter.remaining(Collections.singletonList("newmod:effect"), EffectParticleSettings.DEFAULTS,
                value -> { throw new AssertionError("Disabled filter must not resolve IDs"); }, value -> true) == null);
    }

    public static void idsAreValidatedNormalizedAndCopied() {
        List<String> ids = new ArrayList<>(Arrays.asList("NewMod:Strange/Effect", "newmod:strange/effect", "other:effect"));
        EffectParticleSettings.Values values = new EffectParticleSettings.Values(true, ids);
        ids.clear();
        check(values.hiddenEffects.size() == 2);
        check(values.hides("newmod:strange/effect"));
        check(!values.hides(null));
        for (String id : new String[]{"", "speed", "mod:", ":effect", "mod:bad id", "mod:two:colons", "*:*"}) {
            rejects(() -> new EffectParticleSettings.Values(true, Collections.singleton(id)));
        }
        try { values.hiddenEffects.clear(); throw new AssertionError("Mutable snapshot"); }
        catch (UnsupportedOperationException expected) { }
    }

    public static void draftsDoNotApplyAndKeepUnavailableModIds() {
        EffectParticleSettings.Values before = new EffectParticleSettings.Values(true, Collections.singleton("uninstalled:effect"));
        EffectParticleSettings.Draft draft = new EffectParticleSettings.Draft(before);
        draft.enabled = false;
        draft.setHidden("custom:effect", true);
        check(!before.hides("custom:effect"));
        check(before.enabled);
        EffectParticleSettings.Values after = draft.validated();
        check(after.hiddenEffects.contains("uninstalled:effect"));
        check(after.hiddenEffects.contains("custom:effect"));
        check(!after.hides("custom:effect"));
        draft.setHidden("custom:effect", false);
        check(after.hiddenEffects.contains("custom:effect"));
    }

    public static void filtersOnlyChosenVisibleIdsAndPreservesIdentity() {
        Object visible = new Object(), hidden = new Object(), serverInvisible = new Object(), unknown = new Object();
        List<Object> original = Arrays.asList(visible, hidden, serverInvisible, unknown);
        EffectParticleSettings.Values settings = new EffectParticleSettings.Values(true, Collections.singleton("arbitrary:custom"));
        List<Object> remaining = EffectParticleFilter.remaining(original, settings,
                value -> value == hidden ? "arbitrary:custom" : value == unknown ? null : "another:effect",
                value -> value != serverInvisible);
        check(remaining.size() == 2 && remaining.get(0) == visible && remaining.get(1) == unknown);
        check(original.size() == 4 && original.get(1) == hidden);
        check(EffectParticleFilter.remaining(Collections.singletonList(serverInvisible), settings,
                value -> "arbitrary:custom", value -> false) == null);
    }

    public static void disablingOrMissingSelectionsPreservesNativeMetadata() {
        List<String> effects = Arrays.asList("one:effect", "two:effect");
        EffectParticleSettings.Values disabled = new EffectParticleSettings.Values(false, effects);
        check(EffectParticleFilter.remaining(effects, disabled, value -> value, value -> true) == null);
        EffectParticleSettings.Values missing = new EffectParticleSettings.Values(true, Collections.singleton("missing:effect"));
        check(EffectParticleFilter.remaining(effects, missing, value -> value, value -> true) == null);
        EffectParticleSettings.Values all = new EffectParticleSettings.Values(true, effects);
        check(EffectParticleFilter.remaining(effects, all, value -> value, value -> true).isEmpty());
    }

    public static void settingsRoundTripAndPreserveUnknownProperties() throws Exception {
        Path directory = Files.createTempDirectory("htk-particles-");
        Path file = directory.resolve(EffectParticleSettings.FILE_NAME);
        try {
            Files.write(file, "enabled=true\nhiddenEffects=removed:effect\nunknown.setting=keep\n".getBytes(StandardCharsets.UTF_8));
            EffectParticleSettings settings = new EffectParticleSettings(file);
            settings.load();
            EffectParticleSettings.Draft draft = new EffectParticleSettings.Draft(settings.values());
            draft.setHidden("mod:another", true);
            draft.enabled = false;
            settings.apply(draft.validated());
            EffectParticleSettings reloaded = new EffectParticleSettings(file);
            reloaded.load();
            check(!reloaded.values().enabled);
            check(reloaded.values().hiddenEffects.containsAll(Arrays.asList("removed:effect", "mod:another")));
            Properties properties = new Properties();
            try (InputStream input = Files.newInputStream(file)) { properties.load(input); }
            check("keep".equals(properties.getProperty("unknown.setting")));
            try (java.util.stream.Stream<Path> children = Files.list(directory)) { check(children.count() == 1); }
        } finally { Files.deleteIfExists(file); Files.deleteIfExists(directory); }
    }

    public static void badFilesAreNotOverwrittenAndKeepPreviousSnapshot() throws Exception {
        Path directory = Files.createTempDirectory("htk-particles-bad-");
        Path file = directory.resolve(EffectParticleSettings.FILE_NAME);
        try {
            EffectParticleSettings settings = new EffectParticleSettings(file);
            settings.load();
            check(Files.isRegularFile(file));
            EffectParticleSettings.Values before = settings.values();
            for (String contents : new String[]{"enabled=maybe\n", "hiddenEffects=bad id\n", "hiddenEffects=\\uXXXX\n"}) {
                byte[] bytes = contents.getBytes(StandardCharsets.UTF_8);
                Files.write(file, bytes);
                rejects(() -> { try { settings.load(); } catch (IOException error) { throw new AssertionError(error); } });
                check(Arrays.equals(bytes, Files.readAllBytes(file)));
                check(settings.values() == before);
            }
        } finally { Files.deleteIfExists(file); Files.deleteIfExists(directory); }
    }

    public static void failedSaveDoesNotApplyTheDraft() throws Exception {
        Path directory = Files.createTempDirectory("htk-particles-save-");
        Path blocked = directory.resolve("not-a-directory");
        try {
            Files.write(blocked, new byte[]{1});
            EffectParticleSettings settings = new EffectParticleSettings(blocked.resolve("settings.properties"));
            EffectParticleSettings.Values before = settings.values();
            try {
                settings.apply(new EffectParticleSettings.Values(true, Collections.singleton("custom:effect")));
                throw new AssertionError("Expected failing write");
            } catch (IOException expected) { }
            check(settings.values() == before);
        } finally { Files.deleteIfExists(blocked); Files.deleteIfExists(directory); }
    }

    public static void commandRequiresARealRegistryEntryAndStrictBoolean() {
        final List<String> writes = new ArrayList<>();
        HtkSettingsCommand.Backend backend = new HtkSettingsCommand.Backend() {
            @Override public void setBoolean(String category, String key, boolean value) { writes.add(category + "." + key + "=" + value); }
            @Override public void setNumber(String category, String key, double value) { throw new AssertionError(); }
            @Override public boolean isEffectRegistered(String id) { return "newmod:custom/effect".equals(id); }
            @Override public void setEffectHidden(String id, boolean hidden) { writes.add(id + "=" + hidden); }
        };
        check(!HtkSettingsCommand.apply("particles", "not-installed:effect", "on", backend).success);
        check(!HtkSettingsCommand.apply("particles", "newmod:custom/effect", "true", backend).success);
        check(!HtkSettingsCommand.apply("particles", "bad:multiple:colons", "on", backend).success);
        check(!HtkSettingsCommand.apply("particles", "speed", "on", backend).success);
        check(writes.isEmpty());
        check(HtkSettingsCommand.apply("particles", "newmod:custom/effect", "on", backend).success);
        check(HtkSettingsCommand.apply("PARTICLES", "ENABLED", "off", backend).success);
        check(HtkSettingsCommand.apply("particles", "newmod:custom/effect", "off", backend).success);
        check(writes.equals(Arrays.asList("newmod:custom/effect=true", "particles.enabled=false", "newmod:custom/effect=false")));
        writes.clear();
        check(HtkSettingsCommand.apply("particles", "all", "on", backend).success);
        check(!HtkSettingsCommand.apply("particles", "all", "invalid", backend).success);
        check(HtkSettingsCommand.apply("particles", "all", "off", backend).success);
        check(writes.equals(Arrays.asList("particles.all=true", "particles.all=false")));

        EffectParticleSettings.Draft bulk = new EffectParticleSettings.Draft(
                new EffectParticleSettings.Values(false, Collections.singleton("absent:effect")));
        List<String> registered = Arrays.asList("minecraft:speed", "newmod:custom/effect");
        bulk.setAllHidden(registered, true);
        check(bulk.validated().hides("minecraft:speed") && bulk.validated().hides("newmod:custom/effect"));
        bulk.setHidden("minecraft:speed", false);
        check(!bulk.hidden("minecraft:speed") && bulk.hidden("newmod:custom/effect"));
        bulk.setAllHidden(registered, false);
        check(bulk.enabled && bulk.validated().hiddenEffects.equals(Collections.singleton("absent:effect")));
    }

    private static void rejects(Runnable action) {
        try { action.run(); throw new AssertionError("Expected invalid settings"); }
        catch (IllegalArgumentException expected) { }
    }
    private static void check(boolean condition) { if (!condition) throw new AssertionError(); }
}
