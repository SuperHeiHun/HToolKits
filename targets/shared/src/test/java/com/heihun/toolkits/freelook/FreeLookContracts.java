package com.heihun.toolkits.freelook;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Properties;

/** Identical pure-Java contracts on Java 8/17/21; no JUnit, loader, Minecraft or window references. */
public final class FreeLookContracts {
    private FreeLookContracts() {}
    private static void check(boolean value) { if (!value) throw new AssertionError("FreeLook contract failed"); }
    private static void near(double expected, double actual) { if (!Double.isFinite(actual) || Math.abs(expected - actual) > 0.00001D) throw new AssertionError(expected + " != " + actual); }
    private interface Checked { void run() throws Exception; }
    private static void rejects(Class<? extends Throwable> type, Checked call) throws Exception {
        try { call.run(); } catch (Throwable error) { if (type.isInstance(error)) return; throw new AssertionError(error); }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
    private static FreeLookController camera(float yaw, float pitch) {
        FreeLookController result = new FreeLookController();
        check(result.begin(new Object(), new Object(), 0, yaw, pitch)); return result;
    }

    public static void startsInactiveAndDoesNotConsumeAngles() {
        FreeLookController c = new FreeLookController(); c.turn(40, 40, 1); check(!c.active()); near(0, c.yaw()); near(0, c.pitch());
    }
    public static void remembersEveryOriginalPerspectiveWithoutReplacingAnActiveSnapshot() {
        for (int perspective = 0; perspective < 3; perspective++) {
            FreeLookController c = new FreeLookController();
            check(c.begin(new Object(), new Object(), perspective, 20, 30));
            check(!c.begin(new Object(), new Object(), 0, 90, 10)); near(20, c.yaw());
            c.end(); check(!c.active()); check(c.previousPerspective() == perspective);
        }
    }
    public static void bindsToWorldPlayerAndEligibility() {
        Object world = new Object(), player = new Object(); FreeLookController c = new FreeLookController();
        check(c.begin(world, player, 1, 0, 0)); check(c.valid(world, player, true));
        check(!c.valid(new Object(), player, true)); check(!c.valid(world, new Object(), true));
        check(!c.valid(world, player, false)); check(!c.valid(null, null, true)); c.end(); check(!c.valid(world, player, true));
    }
    public static void rejectsInvalidStarts() {
        FreeLookController c = new FreeLookController(); Object world = new Object(), player = new Object();
        check(!c.begin(null, player, 0, 0, 0)); check(!c.begin(world, null, 0, 0, 0));
        check(!c.begin(world, player, -1, 0, 0)); check(!c.begin(world, player, 3, 0, 0));
        check(!c.begin(world, player, 0, Float.NaN, 0)); check(!c.begin(world, player, 0, 0, Float.POSITIVE_INFINITY));
        check(!c.active());
    }
    public static void appliesVanillaTurnFactorAndExtraSensitivity() {
        FreeLookController c = camera(20, 10); c.turn(10, -20, 2); near(23, c.yaw()); near(4, c.pitch());
    }
    public static void clampsPitchAndWrapsYaw() {
        FreeLookController c = camera(450, 120); near(90, c.yaw()); near(90, c.pitch());
        c.turn(2400, -20000, 1); near(90, c.yaw()); near(-90, c.pitch());
    }
    public static void ignoresNonFiniteInputWithoutCorruptingCamera() {
        FreeLookController c = camera(20, 10);
        for (double value : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            c.turn(value, 0, 1); c.turn(0, value, 1); c.turn(10, 10, value);
        }
        c.turn(10, 10, 0); c.turn(10, 10, -1); near(20, c.yaw()); near(10, c.pitch());
    }
    public static void keepsTheFirstMouseDeltaAfterEnable() {
        FreeLookController c = camera(0, 0); c.turn(10, 20, 1);
        near(1.5, c.yaw()); near(3, c.pitch()); c.offset(4); near(1.5, c.yaw()); near(3, c.pitch());
    }
    public static void cameraOffsetsMatchMinecraftAxesAndDistance() {
        FreeLookController.Offset offset = camera(0, 0).offset(4); near(0, offset.x); near(0, offset.y); near(-4, offset.z);
        offset = camera(90, 0).offset(4); near(4, offset.x); near(0, offset.y); near(0, offset.z);
        offset = camera(0, 90).offset(4); near(0, offset.x); near(4, offset.y); near(0, offset.z);
        offset = camera(45, 30).offset(16); near(16, Math.sqrt(offset.x * offset.x + offset.y * offset.y + offset.z * offset.z));
    }
    public static void keyLatchPreventsHoldRepeatMenuCarryAndAllowsQuickTaps() {
        FreeLookKeyLatch key = new FreeLookKeyLatch(); check(key.update(true, true, true)); check(!key.update(true, true, true));
        check(!key.update(false, false, true)); check(!key.update(true, true, false)); check(!key.update(true, true, true));
        check(!key.update(false, false, true)); check(key.update(false, true, true));
    }
    public static void defaultsPersistAndRoundTrip(Path directory) throws Exception {
        Path file = directory.resolve("freelook.properties"); FreeLookSettings s = new FreeLookSettings(file); s.load();
        check(Files.isRegularFile(file)); check(s.values().enabled); near(4, s.values().distance); near(1, s.values().sensitivity);
        check(!s.values().collision);
        s.apply(new FreeLookSettings.Values(false, 16, 5, true)); FreeLookSettings loaded = new FreeLookSettings(file); loaded.load();
        check(loaded.values().collision && new FreeLookSettings.Draft(loaded.values()).validated().collision);
        check(!loaded.values().enabled); near(16, loaded.values().distance); near(5, loaded.values().sensitivity);
    }
    public static void preservesUnknownProperties(Path directory) throws Exception {
        Path file = directory.resolve("unknown.properties"); Files.write(file, "custom.key=keep\nenabled=true\n".getBytes(StandardCharsets.ISO_8859_1));
        FreeLookSettings s = new FreeLookSettings(file); s.load(); s.apply(new FreeLookSettings.Values(true, 8, 0.5));
        Properties p = new Properties(); try (java.io.InputStream in = Files.newInputStream(file)) { p.load(in); }
        check("keep".equals(p.getProperty("custom.key")));
    }
    public static void invalidReloadPreservesFileAndLiveValues(Path directory) throws Exception {
        Path file = directory.resolve("invalid.properties"); FreeLookSettings s = new FreeLookSettings(file); s.load();
        s.apply(new FreeLookSettings.Values(false, 8, 2));
        for (String data : new String[]{"enabled=maybe", "collision=maybe", "cameraDistance=NaN", "sensitivity=Infinity", "cameraDistance=17", "sensitivity=0.01"}) {
            byte[] bad = data.getBytes(StandardCharsets.ISO_8859_1); Files.write(file, bad);
            rejects(IllegalArgumentException.class, s::load); check(java.util.Arrays.equals(bad, Files.readAllBytes(file)));
            check(!s.values().enabled); near(8, s.values().distance); near(2, s.values().sensitivity);
        }
    }
    public static void validatesBoundariesAndNonFiniteValues() throws Exception {
        new FreeLookSettings.Values(true, 0.5, 0.05); new FreeLookSettings.Values(true, 16, 5);
        for (double d : new double[]{0.49, 16.01, Double.NaN, Double.POSITIVE_INFINITY})
            rejects(IllegalArgumentException.class, () -> new FreeLookSettings.Values(true, d, 1));
        for (double d : new double[]{0.049, 5.01, Double.NaN, Double.NEGATIVE_INFINITY})
            rejects(IllegalArgumentException.class, () -> new FreeLookSettings.Values(true, 4, d));
    }
    public static void editorDraftsDoNotMutateOrSaveUntilApplied(Path directory) throws Exception {
        FreeLookSettings s = new FreeLookSettings(directory.resolve("draft.properties")); s.load();
        byte[] before = Files.readAllBytes(s.file()); FreeLookSettings.Draft draft = new FreeLookSettings.Draft(s.values());
        draft.enabled = false; draft.distance = 12; draft.sensitivity = 2;
        check(s.values().enabled); near(4, s.values().distance); check(java.util.Arrays.equals(before, Files.readAllBytes(s.file())));
        s.apply(draft.validated()); check(!s.values().enabled); near(12, s.values().distance);
        draft.reset(FreeLookSettings.DEFAULTS); check(draft.enabled); near(4, draft.distance); check(!s.values().enabled);
    }
    public static void failedSaveDoesNotChangeLiveStateOrLeakTemporaryFiles(Path directory) throws Exception {
        Path target = directory.resolve("blocked.properties"); Files.createDirectory(target); Files.write(target.resolve("child"), new byte[]{1});
        FreeLookSettings s = new FreeLookSettings(target);
        rejects(java.io.IOException.class, () -> s.apply(new FreeLookSettings.Values(false, 8, 2)));
        check(s.values().enabled); near(4, s.values().distance);
        try (java.util.stream.Stream<Path> entries = Files.list(directory)) { check(entries.noneMatch(p -> p.getFileName().toString().endsWith(".tmp"))); }
    }
}
