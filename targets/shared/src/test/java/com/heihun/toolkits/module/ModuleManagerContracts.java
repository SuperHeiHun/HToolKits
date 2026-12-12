package com.heihun.toolkits.module;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Pure-Java module manager contracts shared by the Java 8, 17 and 21 test adapters. */
public final class ModuleManagerContracts {
    private ModuleManagerContracts() { }

    private static void check(boolean value) {
        if (!value) throw new AssertionError("Module manager contract failed");
    }

    private static void rejects(Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable error) {
            if (type.isInstance(error)) return;
            throw new AssertionError("Expected " + type.getName() + ", got " + error, error);
        }
        throw new AssertionError("Expected " + type.getName());
    }

    private static ModuleDescriptor descriptor(String id, ModuleSide side, ModuleLifecycle lifecycle,
                                               ModuleFailurePolicy failure, ModuleDependency... dependencies) {
        return new ModuleDescriptor(id, id, id + " test module", "1.0.0", side, lifecycle, failure,
                Arrays.asList(dependencies));
    }

    private static ModuleManager manager(ModuleRegistry registry, ModuleRuntimeSide side) {
        Logger logger = Logger.getLogger("HToolKits.ModuleTest." + System.nanoTime());
        logger.setLevel(Level.OFF);
        return new ModuleManager(registry, side, logger, Collections.<Class<?>, Object>emptyMap());
    }

    public static void validatesIdsVersionsAndDuplicateDependencies() {
        rejects(IllegalArgumentException.class, () -> descriptor("Gamma", ModuleSide.COMMON,
                ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE));
        rejects(IllegalArgumentException.class, () -> descriptor("htk:bad id", ModuleSide.COMMON,
                ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE));
        rejects(IllegalArgumentException.class, () -> new ModuleDescriptor("htk:version", "name", "description",
                "1.0", ModuleSide.COMMON, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE,
                Collections.<ModuleDependency>emptyList()));
        rejects(IllegalArgumentException.class, () -> new ModuleDescriptor("htk:duplicate", "name", "description",
                "1.0.0", ModuleSide.COMMON, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE,
                Arrays.asList(new ModuleDependency("htk:base", "1.0.0", false),
                        new ModuleDependency("htk:base", "1.0.0", true))));
        check(ModuleVersion.parse("1.2.0").compareTo(ModuleVersion.parse("1.1.99")) > 0);
        check(ModuleVersion.parse("1.0.0-rc.1").compareTo(ModuleVersion.parse("1.0.0")) < 0);
    }

    public static void keepsLegacyOnlyModulesOutOfModernCatalogs() {
        check(ModuleCatalog.find("htk:no_unicode") == null);
        boolean legacy = false;
        for (ModuleDescriptor descriptor : ModuleCatalog.legacyBuiltIns()) {
            if ("htk:no_unicode".equals(descriptor.id())) legacy = true;
        }
        check(legacy);
    }

    public static void rejectsDuplicateModuleIdsAndFreezesAfterManagerCreation() {
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new TestModule(descriptor("htk:one", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE), new ArrayList<String>(), "one"));
        rejects(IllegalArgumentException.class, () -> registry.register(new TestModule(descriptor("htk:one",
                ModuleSide.COMMON, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE), new ArrayList<String>(), "duplicate")));
        manager(registry, ModuleRuntimeSide.CLIENT);
        check(registry.isFrozen());
        rejects(IllegalStateException.class, () -> registry.register(new TestModule(descriptor("htk:two",
                ModuleSide.COMMON, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE), new ArrayList<String>(), "two")));
    }

    public static void resolvesDependenciesBeforeConsumersAndProvidesTypedServices() {
        final Object marker = new Object();
        Map<Class<?>, Object> services = new HashMap<Class<?>, Object>();
        services.put(Object.class, marker);
        List<String> calls = new ArrayList<String>();
        ModuleRegistry registry = new ModuleRegistry();
        TestModule consumer = new TestModule(new ModuleDescriptor("htk:consumer", "consumer", "consumer test",
                "1.0.0", ModuleSide.CLIENT, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE,
                Collections.singletonList(new ModuleDependency("htk:provider", "1.0.0", false))), calls, "consumer");
        consumer.onInitialize = context -> check(context.service(Object.class) == marker);
        registry.register(consumer);
        registry.register(new TestModule(descriptor("htk:provider", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE), calls, "provider"));
        Logger logger = Logger.getLogger("HToolKits.ModuleTest.order." + System.nanoTime());
        logger.setLevel(Level.OFF);
        ModuleManager manager = new ModuleManager(registry, ModuleRuntimeSide.CLIENT, logger, services);
        manager.initialize();
        check(manager.initializationOrder().equals(Arrays.asList("htk:provider", "htk:consumer")));
        check(calls.equals(Arrays.asList("init:provider", "init:consumer")));
        check(manager.status("htk:consumer").state() == ModuleState.ENABLED);
    }

    public static void rejectsMissingAndIncompatibleRequiredDependencies() {
        ModuleRegistry missing = new ModuleRegistry();
        missing.register(new TestModule(new ModuleDescriptor("htk:consumer", "consumer", "consumer test", "1.0.0",
                ModuleSide.COMMON, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE,
                Collections.singletonList(new ModuleDependency("htk:missing", "1.0.0", false))),
                new ArrayList<String>(), "consumer"));
        ModuleManager first = manager(missing, ModuleRuntimeSide.SERVER);
        first.resolve();
        check(first.status("htk:consumer").state() == ModuleState.FAILED);

        ModuleRegistry oldVersion = new ModuleRegistry();
        oldVersion.register(new TestModule(descriptor("htk:consumer", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE, new ModuleDependency("htk:provider", "2.0.0", false)),
                new ArrayList<String>(), "consumer"));
        oldVersion.register(new TestModule(descriptor("htk:provider", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE), new ArrayList<String>(), "provider"));
        ModuleManager second = manager(oldVersion, ModuleRuntimeSide.SERVER);
        second.resolve();
        check(second.status("htk:consumer").state() == ModuleState.FAILED);
        check(second.status("htk:provider").state() == ModuleState.RESOLVED);
    }

    public static void propagatesUnresolvableRequiredDependenciesBeforeInitialization() {
        List<String> calls = new ArrayList<String>();
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new TestModule(descriptor("htk:consumer", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE, new ModuleDependency("htk:provider", "1.0.0", false)), calls, "consumer"));
        registry.register(new TestModule(descriptor("htk:provider", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE, new ModuleDependency("htk:missing", "1.0.0", false)), calls, "provider"));
        ModuleManager manager = manager(registry, ModuleRuntimeSide.CLIENT);
        manager.resolve();
        check(manager.status("htk:provider").state() == ModuleState.FAILED);
        check(manager.status("htk:consumer").state() == ModuleState.FAILED);
        check(manager.initializationOrder().isEmpty());
        manager.initialize();
        check(calls.isEmpty());
    }

    public static void detectsRequiredDependencyCyclesBeforeInitialization() {
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new TestModule(descriptor("htk:first", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE, new ModuleDependency("htk:second", "1.0.0", false)),
                new ArrayList<String>(), "first"));
        registry.register(new TestModule(descriptor("htk:second", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE, new ModuleDependency("htk:first", "1.0.0", false)),
                new ArrayList<String>(), "second"));
        ModuleManager manager = manager(registry, ModuleRuntimeSide.CLIENT);
        manager.resolve();
        check(manager.status("htk:first").state() == ModuleState.FAILED);
        check(manager.status("htk:second").state() == ModuleState.FAILED);
        check(manager.initializationOrder().isEmpty());
    }

    public static void filtersSideAndDoesNotPermitCrossSideActivation() {
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new TestModule(descriptor("htk:client", ModuleSide.CLIENT, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE), new ArrayList<String>(), "client"));
        registry.register(new TestModule(descriptor("htk:server", ModuleSide.SERVER, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE), new ArrayList<String>(), "server"));
        ModuleManager manager = manager(registry, ModuleRuntimeSide.CLIENT);
        manager.initialize();
        check(manager.status("htk:client").state() == ModuleState.ENABLED);
        check(manager.status("htk:server").state() == ModuleState.DISABLED);
        check(!manager.setEnabled("htk:server", true).applied());
        check(manager.status("htk:server").state() == ModuleState.DISABLED);
    }

    public static void isolatesNormalInitializationFailureAndCleansPartialResources() {
        List<String> calls = new ArrayList<String>();
        ModuleRegistry registry = new ModuleRegistry();
        TestModule broken = new TestModule(descriptor("htk:broken", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE), calls, "broken");
        broken.onInitialize = context -> {
            context.own(() -> calls.add("cleanup:broken"));
            throw new Exception("expected test failure");
        };
        registry.register(broken);
        registry.register(new TestModule(descriptor("htk:independent", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE), calls, "independent"));
        ModuleManager manager = manager(registry, ModuleRuntimeSide.SERVER);
        manager.initialize();
        check(manager.status("htk:broken").state() == ModuleState.FAILED);
        check(manager.status("htk:independent").state() == ModuleState.ENABLED);
        check(calls.contains("cleanup:broken"));
        manager.shutdown();
        check(manager.status("htk:independent").state() == ModuleState.STOPPED);
    }

    public static void protectionCriticalInitializationFailureFailsFast() {
        ModuleRegistry registry = new ModuleRegistry();
        TestModule critical = new TestModule(descriptor("htk:protection", ModuleSide.SERVER, ModuleLifecycle.STARTUP_ONLY,
                ModuleFailurePolicy.PROTECTION_CRITICAL), new ArrayList<String>(), "protection");
        critical.onInitialize = context -> { throw new Exception("protection boot failure"); };
        registry.register(critical);
        ModuleManager manager = manager(registry, ModuleRuntimeSide.SERVER);
        rejects(ModuleManager.ModuleInitializationException.class, manager::initialize);
        check(manager.status("htk:protection").state() == ModuleState.FAILED);
    }

    public static void runtimeEnableDisableOwnsResourcesAndProtectsDependencies() {
        List<String> calls = new ArrayList<String>();
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new TestModule(new ModuleDescriptor("htk:consumer", "consumer", "consumer test", "1.0.0",
                ModuleSide.COMMON, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE,
                Collections.singletonList(new ModuleDependency("htk:provider", "1.0.0", false))), calls, "consumer"));
        registry.register(new TestModule(descriptor("htk:provider", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE), calls, "provider"));
        ModuleManager manager = manager(registry, ModuleRuntimeSide.CLIENT);
        manager.initialize();
        check(!manager.setEnabled("htk:provider", false).applied());
        check(manager.status("htk:provider").state() == ModuleState.ENABLED);
        check(manager.setEnabled("htk:consumer", false).applied());
        check(manager.status("htk:consumer").state() == ModuleState.DISABLED);
        check(manager.setEnabled("htk:consumer", true).applied());
        check(manager.status("htk:consumer").state() == ModuleState.ENABLED);
        manager.shutdown();
        check(manager.status("htk:provider").state() == ModuleState.STOPPED);
        check(manager.status("htk:consumer").state() == ModuleState.STOPPED);
    }

    public static void startupOnlyModulesReportRestartInsteadOfPretendingToUnload() {
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new TestModule(descriptor("htk:startup", ModuleSide.CLIENT, ModuleLifecycle.STARTUP_ONLY,
                ModuleFailurePolicy.ISOLATABLE), new ArrayList<String>(), "startup"));
        ModuleManager manager = manager(registry, ModuleRuntimeSide.CLIENT);
        manager.initialize();
        check(manager.requiresRestart("htk:startup"));
        ModuleManager.ModuleActionResult result = manager.setEnabled("htk:startup", false);
        check(!result.applied() && result.restartRequired());
        check(manager.status("htk:startup").state() == ModuleState.ENABLED);
    }

    public static void reloadAndShutdownFollowOwnershipOrder() {
        List<String> calls = new ArrayList<String>();
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new TestModule(descriptor("htk:first", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE), calls, "first"));
        registry.register(new TestModule(descriptor("htk:second", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE, new ModuleDependency("htk:first", "1.0.0", false)), calls, "second"));
        ModuleManager manager = manager(registry, ModuleRuntimeSide.SERVER);
        manager.initialize();
        manager.reload();
        manager.shutdown();
        check(calls.indexOf("reload:first") < calls.indexOf("shutdown:second"));
        check(calls.indexOf("shutdown:second") < calls.indexOf("shutdown:first"));
        rejects(IllegalStateException.class, manager::initialize);
    }

    public static void closesOwnedResourcesInReverseOrderExactlyOnce() {
        List<String> calls = new ArrayList<String>();
        ModuleRegistry registry = new ModuleRegistry();
        TestModule module = new TestModule(descriptor("htk:resources", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE), calls, "resources");
        module.onInitialize = context -> {
            context.own(() -> calls.add("close:first"));
            context.own(() -> calls.add("close:second"));
        };
        registry.register(module);
        ModuleManager manager = manager(registry, ModuleRuntimeSide.SERVER);
        manager.initialize();
        manager.shutdown();
        manager.shutdown();
        check(calls.indexOf("close:second") < calls.indexOf("close:first"));
        check(Collections.frequency(calls, "close:first") == 1);
        check(Collections.frequency(calls, "close:second") == 1);
        check(manager.status("htk:resources").state() == ModuleState.STOPPED);
    }

    public static void runtimeFacadeGatesAndRestoresModuleBehavior() {
        BuiltinModuleRuntime.clearForTests();
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new TestModule(descriptor("htk:runtime_gate", ModuleSide.CLIENT, ModuleLifecycle.RUNTIME,
                ModuleFailurePolicy.ISOLATABLE), new ArrayList<String>(), "runtime_gate"));
        ModuleManager manager = manager(registry, ModuleRuntimeSide.CLIENT);
        manager.initialize();
        BuiltinModuleRuntime.attach(manager);
        check(BuiltinModuleRuntime.isEnabled("htk:runtime_gate"));
        check(BuiltinModuleRuntime.setEnabled("htk:runtime_gate", false).applied());
        check(!BuiltinModuleRuntime.isEnabled("htk:runtime_gate"));
        check(BuiltinModuleRuntime.setEnabled("htk:runtime_gate", true).applied());
        check(BuiltinModuleRuntime.isEnabled("htk:runtime_gate"));
        BuiltinModuleRuntime.clearForTests();
    }

    private interface Initializer { void run(ModuleContext context) throws Exception; }

    private static final class TestModule implements HtkModule {
        private final ModuleDescriptor descriptor;
        private final List<String> calls;
        private final String name;
        private Initializer onInitialize;

        private TestModule(ModuleDescriptor descriptor, List<String> calls, String name) {
            this.descriptor = descriptor;
            this.calls = calls;
            this.name = name;
        }

        @Override public ModuleDescriptor descriptor() { return descriptor; }
        @Override public void initialize(ModuleContext context) throws Exception {
            calls.add("init:" + name);
            if (onInitialize != null) onInitialize.run(context);
        }
        @Override public void reload(ModuleContext context) { calls.add("reload:" + name); }
        @Override public void shutdown(ModuleContext context) { calls.add("shutdown:" + name); }
    }
}
