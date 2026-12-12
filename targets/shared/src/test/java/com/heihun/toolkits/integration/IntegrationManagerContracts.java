package com.heihun.toolkits.integration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Pure-Java integration manager contracts; probes stand in for native Loader ModList adapters. */
public final class IntegrationManagerContracts {
    private IntegrationManagerContracts() { }
    private static void check(boolean value) { if (!value) throw new AssertionError("Integration contract failed"); }
    private static void rejects(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); }
        catch (Throwable error) {
            if (type.isInstance(error)) return;
            throw new AssertionError("Expected " + type.getName() + ", got " + error, error);
        }
        throw new AssertionError("Expected " + type.getName());
    }
    private static Logger logger() {
        Logger logger = Logger.getLogger("HToolKits.IntegrationTest." + System.nanoTime());
        logger.setLevel(Level.OFF);
        return logger;
    }
    private static IntegrationDescriptor descriptor(String id, IntegrationSide side) {
        return new IntegrationDescriptor(id, id, id + ".mod", side);
    }

    public static void validatesCatalogAndIdentity() {
        check(IntegrationCatalog.builtIns().size() == 4);
        check("yet_another_config_lib_v3".equals(IntegrationCatalog.builtIns().get(0).optionalModId()));
        check(IntegrationCatalog.forLoader(IntegrationLoader.FORGE_1_12_2).size() == 1);
        check(IntegrationCatalog.forLoader(IntegrationLoader.FORGE_1_20_1).size() == 3);
        check(IntegrationCatalog.forLoader(IntegrationLoader.NEOFORGE_1_21_1).size() == 3);
        check("[3.6.6,4)".equals(IntegrationCatalog.builtIns().get(0).versionRange().source()));
        rejects(IllegalArgumentException.class, () -> new IntegrationDescriptor("bad id", "x", "x", IntegrationSide.CLIENT));
        rejects(IllegalArgumentException.class, () -> new IntegrationDescriptor("htk:x", "", "x", IntegrationSide.CLIENT));
    }

    public static void versionRangesRespectInclusiveAndExclusiveBounds() {
        IntegrationVersionRange range = IntegrationVersionRange.parse("[3.6.6,4)");
        check(range.includes("3.6.6"));
        check(!range.includes("3.6.6-beta.1"));
        check(range.includes("3.6.6+1.20.1"));
        check(range.includes("3.10.2"));
        check(!range.includes("3.6.5"));
        check(!range.includes("4.0.0"));
        check(IntegrationVersionRange.parse("[1.0,)").includes("99.0.1-beta"));
        rejects(IllegalArgumentException.class, () -> IntegrationVersionRange.parse("[4,3)"));
        rejects(IllegalArgumentException.class, () -> IntegrationVersionRange.parse("[3.6.6,4"));
    }

    public static void rejectsDuplicatesAndFreezesRegistrationAfterResolve() {
        IntegrationManager manager = new IntegrationManager(IntegrationSide.CLIENT, logger());
        IntegrationDescriptor descriptor = descriptor("htk:one", IntegrationSide.CLIENT);
        IntegrationProbe probe = new StaticProbe(ProbeResult.absent("missing"), null);
        manager.register(descriptor, probe);
        rejects(IllegalArgumentException.class, () -> manager.register(descriptor, probe));
        manager.resolve();
        rejects(IllegalStateException.class, () -> manager.register(descriptor("htk:two", IntegrationSide.CLIENT), probe));
    }

    public static void keepsAbsentOptionalDependenciesIsolated() {
        List<String> calls = new ArrayList<String>();
        IntegrationManager manager = new IntegrationManager(IntegrationSide.CLIENT, logger());
        manager.register(descriptor("htk:missing", IntegrationSide.CLIENT), new StaticProbe(ProbeResult.absent("not installed"), calls));
        manager.register(descriptor("htk:independent", IntegrationSide.CLIENT), new StaticProbe(ProbeResult.available("1.2.3"), calls));
        manager.resolve();
        manager.initializeAvailable();
        manager.initializeAvailable();
        check(manager.status("htk:missing").state() == IntegrationState.ABSENT);
        check(manager.status("htk:independent").state() == IntegrationState.AVAILABLE);
        check(calls.equals(Collections.singletonList("init:htk:independent")));
    }

    public static void sideAndVersionProbeResultsAreExposed() {
        IntegrationManager manager = new IntegrationManager(IntegrationSide.SERVER, logger());
        manager.register(descriptor("htk:client", IntegrationSide.CLIENT), new StaticProbe(ProbeResult.available("bad"), null));
        manager.register(descriptor("htk:version", IntegrationSide.SERVER), new StaticProbe(
                ProbeResult.incompatible("0.1", "Requires a newer integration"), null));
        manager.resolve();
        check(manager.status("htk:client").state() == IntegrationState.DISABLED);
        check(manager.status("htk:version").state() == IntegrationState.INCOMPATIBLE);
        check("0.1".equals(manager.status("htk:version").version()));
    }

    public static void incompatibleAvailableVersionIsNotInitialized() {
        final List<String> calls = new ArrayList<String>();
        IntegrationManager manager = new IntegrationManager(IntegrationSide.CLIENT, logger());
        manager.register(new IntegrationDescriptor("htk:bounded", "Bounded", "bounded.mod", IntegrationSide.CLIENT,
                "[2.0,3)"), new StaticProbe(ProbeResult.available("1.9.9"), calls));
        manager.register(new IntegrationDescriptor("htk:good_bounded", "Good", "good.mod", IntegrationSide.CLIENT,
                "[1.0,2)"), new StaticProbe(ProbeResult.available("1.4.0"), calls));
        manager.initializeAvailable();
        check(manager.status("htk:bounded").state() == IntegrationState.INCOMPATIBLE);
        check(manager.status("htk:bounded").message().contains("[2.0,3)"));
        check(manager.status("htk:good_bounded").state() == IntegrationState.AVAILABLE);
        check(calls.equals(Collections.singletonList("init:htk:good_bounded")));
    }

    public static void unknownVersionsAreIncompatibleWithoutInitializing() {
        final List<String> calls = new ArrayList<String>();
        IntegrationManager manager = new IntegrationManager(IntegrationSide.CLIENT, logger());
        manager.register(descriptor("htk:blank", IntegrationSide.CLIENT), new StaticProbe(ProbeResult.available(""), calls));
        manager.register(descriptor("htk:unknown", IntegrationSide.CLIENT), new StaticProbe(ProbeResult.available("unknown"), calls));
        manager.initializeAvailable();
        check(manager.status("htk:blank").state() == IntegrationState.INCOMPATIBLE);
        check(manager.status("htk:unknown").state() == IntegrationState.INCOMPATIBLE);
        check(calls.isEmpty());
    }

    public static void failedProbeAndInitializationDoNotAbortOtherIntegrations() {
        IntegrationManager manager = new IntegrationManager(IntegrationSide.CLIENT, logger());
        manager.register(descriptor("htk:probe_failure", IntegrationSide.CLIENT), new IntegrationProbe() {
            @Override public ProbeResult probe(IntegrationDescriptor ignored) throws Exception { throw new Exception("probe"); }
            @Override public void initialize(IntegrationDescriptor ignored) { }
        });
        manager.register(descriptor("htk:init_failure", IntegrationSide.CLIENT), new StaticProbe(ProbeResult.available("1"), null) {
            @Override public void initialize(IntegrationDescriptor ignored) throws Exception { throw new Exception("init"); }
        });
        manager.register(descriptor("htk:good", IntegrationSide.CLIENT), new StaticProbe(ProbeResult.available("1"), null));
        manager.initializeAvailable();
        check(manager.status("htk:probe_failure").state() == IntegrationState.FAILED);
        check(manager.status("htk:init_failure").state() == IntegrationState.FAILED);
        check(manager.status("htk:good").message().equals("Initialized"));
    }

    private static class StaticProbe implements IntegrationProbe {
        private final ProbeResult result;
        private final List<String> calls;
        private StaticProbe(ProbeResult result, List<String> calls) { this.result = result; this.calls = calls; }
        @Override public ProbeResult probe(IntegrationDescriptor descriptor) { return result; }
        @Override public void initialize(IntegrationDescriptor descriptor) throws Exception { if (calls != null) calls.add("init:" + descriptor.id()); }
    }
}
