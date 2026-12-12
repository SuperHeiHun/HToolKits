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

    public static void contributionRegistrationAndLifecycleCleanup() {
        ExtensionRuntime.clearForTests();
        final List<String> calls = new ArrayList<String>();
        final ExtensionContext[] savedContext = new ExtensionContext[1];
        check(ExtensionRuntime.register(new HtkExtension() {
            private final ExtensionDescriptor descriptor = ExtensionManagerContracts.descriptor(
                    "htkext:contributions", ExtensionSide.COMMON, "1.0.0");
            @Override public ExtensionDescriptor descriptor() { return descriptor; }
            @Override public void initialize(ExtensionContext context) {
                savedContext[0] = context;
                context.registerModule(new ExtensionModule() {
                    @Override public String id() { return "sample_module"; }
                    @Override public void initialize(ExtensionContext ignored) { calls.add("module:init"); }
                    @Override public void shutdown(ExtensionContext ignored) { calls.add("module:stop"); }
                    @Override public void reload(ExtensionContext ignored) { calls.add("module:reload"); }
                });
                context.registerConfig(new ExtensionConfig() {
                    @Override public String id() { return "sample_config"; }
                    @Override public java.util.Map<String, String> defaults() {
                        return Collections.singletonMap("enabled", "true");
                    }
                });
                context.registerEvent(new ExtensionEvent() {
                    @Override public String id() { return "sample_event"; }
                    @Override public Class<?> eventType() { return Object.class; }
                    @Override public void handle(Object event) { calls.add("event"); }
                });
                context.registerCommand(new ExtensionCommand() {
                    @Override public String id() { return "sample_command"; }
                    @Override public String usage() { return "/sample"; }
                    @Override public String execute(String[] arguments) { return "ok"; }
                });
            }
            @Override public void reload(ExtensionContext context) { calls.add("extension:reload"); }
            @Override public void shutdown(ExtensionContext context) { calls.add("extension:stop"); }
        }));
        HtkExtension duplicate = extension(descriptor("htkext:contributions", ExtensionSide.COMMON, "1.0.0"), calls);
        check(!ExtensionRuntime.register(duplicate));
        check(ExtensionRuntime.registrationFailures().size() == 1);
        ExtensionRuntime.initialize("1.0.2", ExtensionSide.CLIENT, logger());
        List<ExtensionRegistrar.Registration<?>> registrations = ExtensionRuntime.registrations("htkext:contributions");
        check(registrations.size() == 4);
        check(registrations.get(0).value() instanceof ExtensionModule);
        check(registrations.get(1).value() instanceof ExtensionConfig);
        check(registrations.get(2).value() instanceof ExtensionEvent);
        check(registrations.get(3).value() instanceof ExtensionCommand);
        check(calls.equals(Collections.singletonList("module:init")));
        try {
            savedContext[0].registerConfig(new ExtensionConfig() {
                @Override public String id() { return "late_config"; }
                @Override public java.util.Map<String, String> defaults() { return Collections.emptyMap(); }
            });
            throw new AssertionError("Registration remained open after extension initialization");
        } catch (IllegalStateException expected) { }
        check(ExtensionRuntime.registrations("htkext:contributions").size() == 4);
        ExtensionRuntime.reload();
        check(calls.equals(Arrays.asList("module:init", "extension:reload", "module:reload")));
        ExtensionRuntime.shutdown();
        check(calls.equals(Arrays.asList("module:init", "extension:reload", "module:reload", "module:stop", "extension:stop")));
        check(ExtensionRuntime.registrationsSnapshot().isEmpty());
        ExtensionRuntime.clearForTests();
    }

    public static void shutdownFailureStillContinuesAndClosesAllResources() {
        ExtensionRuntime.clearForTests();
        final List<String> calls = new ArrayList<String>();
        check(ExtensionRuntime.register(new HtkExtension() {
            private final ExtensionDescriptor descriptor = ExtensionManagerContracts.descriptor(
                    "htkext:shutdown_failure", ExtensionSide.COMMON, "1.0.0");
            @Override public ExtensionDescriptor descriptor() { return descriptor; }
            @Override public void initialize(ExtensionContext context) {
                context.own(() -> calls.add("close:one"));
                context.own(() -> { calls.add("close:two"); throw new IllegalStateException("close failed"); });
            }
            @Override public void shutdown(ExtensionContext context) { calls.add("extension:shutdown"); }
        }));
        ExtensionRuntime.initialize("1.0.2", ExtensionSide.CLIENT, logger());
        ExtensionRuntime.shutdown();
        check(calls.equals(Arrays.asList("extension:shutdown", "close:two", "close:one")));
        ExtensionRuntime.shutdown();
        check(calls.size() == 3);
        ExtensionRuntime.clearForTests();
    }

    public static void partiallyInitializedModuleGetsShutdownAndContextCannotRegisterAfterClose() {
        ExtensionRuntime.clearForTests();
        final List<String> calls = new ArrayList<String>();
        final ExtensionContext[] captured = new ExtensionContext[1];
        check(ExtensionRuntime.register(new HtkExtension() {
            private final ExtensionDescriptor descriptor = ExtensionManagerContracts.descriptor(
                    "htkext:partial", ExtensionSide.COMMON, "1.0.0");
            @Override public ExtensionDescriptor descriptor() { return descriptor; }
            @Override public void initialize(ExtensionContext context) {
                captured[0] = context;
                context.registerModule(new ExtensionModule() {
                    @Override public String id() { return "partial_module"; }
                    @Override public void initialize(ExtensionContext ignored) throws Exception {
                        calls.add("module:init");
                        throw new Exception("partial start");
                    }
                    @Override public void shutdown(ExtensionContext ignored) { calls.add("module:stop"); }
                });
                context.registerConfig(new ExtensionConfig() {
                    @Override public String id() { return "config"; }
                    @Override public java.util.Map<String, String> defaults() { return Collections.emptyMap(); }
                });
            }
        }));
        ExtensionRuntime.initialize("1.0.2", ExtensionSide.CLIENT, logger());
        check("FAILED".equals(ExtensionRuntime.status("htkext:partial")));
        check(calls.equals(Arrays.asList("module:init", "module:stop")));
        check(ExtensionRuntime.registrationsSnapshot().isEmpty());
        try {
            captured[0].registerConfig(new ExtensionConfig() {
                @Override public String id() { return "late"; }
                @Override public java.util.Map<String, String> defaults() { return Collections.emptyMap(); }
            });
            throw new AssertionError("Closed extension context accepted new registrations");
        } catch (IllegalStateException expected) { }
        ExtensionRuntime.clearForTests();
    }

    public static void extensionFailureDoesNotEscapeNormalModConstructorRegistration() {
        ExtensionRuntime.clearForTests();
        check(ExtensionRuntime.register(extension(descriptor("htkext:entry", ExtensionSide.COMMON, "1.0.0"), new ArrayList<String>())));
        check(!ExtensionRuntime.register(extension(descriptor("htkext:entry", ExtensionSide.COMMON, "1.0.0"), new ArrayList<String>())));
        check(ExtensionRuntime.registrationFailures().size() == 1);
        check("htkext:entry".equals(ExtensionRuntime.registrationFailures().get(0).extensionId()));
        ExtensionRuntime.initialize("1.0.2", ExtensionSide.CLIENT, logger());
        check("ENABLED".equals(ExtensionRuntime.status("htkext:entry")));
        ExtensionRuntime.clearForTests();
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
        check(ExtensionRuntime.register(extension(descriptor("htkext:pending", ExtensionSide.COMMON, "1.0.0"), calls)));
        ExtensionRuntime.initialize("1.0.2", ExtensionSide.CLIENT, logger());
        check("ENABLED".equals(ExtensionRuntime.status("htkext:pending")));
        check(calls.equals(Collections.singletonList("init:htkext:pending")));
        ExtensionRuntime.clearForTests();
    }
}
