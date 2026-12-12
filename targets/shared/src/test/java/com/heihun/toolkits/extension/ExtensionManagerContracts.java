package com.heihun.toolkits.extension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Pure-Java SPI contracts; no Loader, Minecraft or extension implementation is loaded. */
public final class ExtensionManagerContracts {
    private ExtensionManagerContracts() { }
    private static void check(boolean value) { if (!value) throw new AssertionError("Extension contract failed"); }
    private static Logger logger() {
        Logger logger = Logger.getLogger("HToolKits.ExtensionTest." + System.nanoTime());
        logger.setLevel(Level.OFF);
        return logger;
    }
    private static ExtensionDescriptor descriptor(String id, ExtensionSide side, String host, ExtensionDependency... dependencies) {
        return new ExtensionDescriptor(id, id, "test extension", "1.0.0", host, side,
                ExtensionLifecycle.RUNTIME, Arrays.asList(dependencies));
    }
    private static ExtensionManager manager(HtkExtension... extensions) {
        ExtensionRegistry registry = new ExtensionRegistry();
        for (HtkExtension extension : extensions) registry.register(extension);
        return new ExtensionManager(registry, "1.0.2", ExtensionSide.CLIENT, logger());
    }
    private static HtkExtension extension(final ExtensionDescriptor descriptor, final List<String> calls) {
        return new HtkExtension() {
            @Override public ExtensionDescriptor descriptor() { return descriptor; }
            @Override public void initialize(ExtensionContext context) { calls.add("init:" + descriptor.id()); }
            @Override public void reload(ExtensionContext context) { calls.add("reload:" + descriptor.id()); }
            @Override public void shutdown(ExtensionContext context) { calls.add("stop:" + descriptor.id()); }
        };
    }

    public static void validatesIdentityAndRegistryFreeze() {
        try { new ExtensionDescriptor("bad", "x", "x", "1.0.0", "1.0.0", ExtensionSide.COMMON, ExtensionLifecycle.RUNTIME, Collections.<ExtensionDependency>emptyList());
            throw new AssertionError("Invalid extension ID accepted");
        } catch (IllegalArgumentException expected) { }
        ExtensionRegistry registry = new ExtensionRegistry();
        HtkExtension first = extension(descriptor("htkext:first", ExtensionSide.COMMON, "1.0.0"), new ArrayList<String>());
        registry.register(first);
        try { registry.register(first); throw new AssertionError("Duplicate extension accepted"); }
        catch (IllegalArgumentException expected) { }
        new ExtensionManager(registry, "1.0.2", ExtensionSide.CLIENT, logger());
        check(registry.isFrozen());
        try { registry.register(extension(descriptor("htkext:second", ExtensionSide.COMMON, "1.0.0"), new ArrayList<String>()));
            throw new AssertionError("Frozen registry accepted extension");
        } catch (IllegalStateException expected) { }
    }

    public static void resolvesDependenciesAndHostVersion() {
        List<String> calls = new ArrayList<String>();
        HtkExtension dependency = extension(descriptor("htkext:base", ExtensionSide.COMMON, "1.0.0"), calls);
        HtkExtension consumer = extension(descriptor("htkext:consumer", ExtensionSide.CLIENT, "1.0.2",
                new ExtensionDependency("htkext:base", "1.0.0")), calls);
        ExtensionManager manager = manager(consumer, dependency);
        manager.initialize();
        check(calls.equals(Arrays.asList("init:htkext:base", "init:htkext:consumer")));
        check(manager.status("htkext:consumer").state() == ExtensionState.ENABLED);

        ExtensionManager tooNew = manager(extension(descriptor("htkext:new", ExtensionSide.COMMON, "2.0.0"), new ArrayList<String>()));
        tooNew.initialize();
        check(tooNew.status("htkext:new").state() == ExtensionState.FAILED);
    }

    public static void sideAndMissingDependencyAreIsolated() {
        ExtensionManager manager = manager(
                extension(descriptor("htkext:client", ExtensionSide.CLIENT, "1.0.0"), new ArrayList<String>()),
                extension(descriptor("htkext:server", ExtensionSide.SERVER, "1.0.0"), new ArrayList<String>()),
                extension(descriptor("htkext:missing", ExtensionSide.COMMON, "1.0.0",
                        new ExtensionDependency("htkext:nope", "1.0.0")), new ArrayList<String>()));
        manager.initialize();
        check(manager.status("htkext:client").state() == ExtensionState.ENABLED);
        check(manager.status("htkext:server").state() == ExtensionState.FAILED);
        check(manager.status("htkext:missing").state() == ExtensionState.FAILED);
    }

    public static void cyclesAreRejectedWithoutStoppingIndependentRoots() {
        List<String> calls = new ArrayList<String>();
        HtkExtension first = extension(descriptor("htkext:first", ExtensionSide.COMMON, "1.0.0",
                new ExtensionDependency("htkext:second", "1.0.0")), calls);
        HtkExtension second = extension(descriptor("htkext:second", ExtensionSide.COMMON, "1.0.0",
                new ExtensionDependency("htkext:first", "1.0.0")), calls);
        HtkExtension independent = extension(descriptor("htkext:independent", ExtensionSide.COMMON, "1.0.0"), calls);
        ExtensionManager manager = manager(first, second, independent);
        manager.initialize();
        check(manager.status("htkext:first").state() == ExtensionState.FAILED);
        check(manager.status("htkext:second").state() == ExtensionState.FAILED);
        check(manager.status("htkext:independent").state() == ExtensionState.ENABLED);
    }

    public static void initializationFailureIsolatedAndResourcesClosed() {
        final List<String> calls = new ArrayList<String>();
        HtkExtension broken = new HtkExtension() {
            @Override public ExtensionDescriptor descriptor() { return ExtensionManagerContracts.descriptor("htkext:broken", ExtensionSide.COMMON, "1.0.0"); }
            @Override public void initialize(ExtensionContext context) throws Exception {
                context.own(() -> calls.add("close:broken"));
                throw new Exception("expected");
            }
        };
        HtkExtension good = extension(descriptor("htkext:good", ExtensionSide.COMMON, "1.0.0"), calls);
        ExtensionManager manager = manager(broken, good);
        manager.initialize();
        check(manager.status("htkext:broken").state() == ExtensionState.FAILED);
        check(manager.status("htkext:good").state() == ExtensionState.ENABLED);
        check(calls.contains("close:broken"));
        manager.reload();
        manager.shutdown();
        check(calls.contains("stop:htkext:good"));
    }

    public static void failedDependencyPreventsConsumerInitialization() {
        List<String> calls = new ArrayList<String>();
        HtkExtension broken = new HtkExtension() {
            @Override public ExtensionDescriptor descriptor() { return ExtensionManagerContracts.descriptor("htkext:broken_dep", ExtensionSide.COMMON, "1.0.0"); }
            @Override public void initialize(ExtensionContext context) throws Exception { throw new Exception("dependency failure"); }
        };
        HtkExtension consumer = extension(descriptor("htkext:consumer_dep", ExtensionSide.COMMON, "1.0.0",
                new ExtensionDependency("htkext:broken_dep", "1.0.0")), calls);
        ExtensionManager manager = manager(consumer, broken);
        manager.initialize();
        check(manager.status("htkext:broken_dep").state() == ExtensionState.FAILED);
        check(manager.status("htkext:consumer_dep").state() == ExtensionState.FAILED);
        check(calls.isEmpty());
    }

    public static void runtimeDiscoveryUsesPendingRegistrations() {
        ExtensionRuntime.clearForTests();
        final List<String> calls = new ArrayList<String>();
        ExtensionRuntime.register(extension(descriptor("htkext:pending", ExtensionSide.COMMON, "1.0.0"), calls));
        ExtensionRuntime.initialize("1.0.2", ExtensionSide.CLIENT, logger());
        check("ENABLED".equals(ExtensionRuntime.status("htkext:pending")));
        check(calls.equals(Collections.singletonList("init:htkext:pending")));
        ExtensionRuntime.clearForTests();
    }
}
