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
        rejects(IllegalArgumentException.class, () -> new IntegrationDescriptor("bad id", "x", "x", IntegrationSide.CLIENT));
        rejects(IllegalArgumentException.class, () -> new IntegrationDescriptor("htk:x", "", "x", IntegrationSide.CLIENT));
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
