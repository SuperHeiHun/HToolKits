package com.heihun.toolkits.module;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Loader-free contracts for protection modules that must fail closed at startup. */
public final class ProtectionLifecycleContracts {
    private ProtectionLifecycleContracts() { }

    public static void descriptorAndOneTimeInitialization(Function<Runnable, HtkModule> factory) {
        AtomicInteger calls = new AtomicInteger();
        HtkModule module = factory.apply(calls::incrementAndGet);
        check(module.descriptor().id().equals("htk:antiboom"));
        check(module.descriptor().side() == ModuleSide.COMMON);
        check(module.descriptor().lifecycle() == ModuleLifecycle.STARTUP_ONLY);
        check(module.descriptor().failurePolicy() == ModuleFailurePolicy.PROTECTION_CRITICAL);
        ModuleManager manager = manager(module, ModuleRuntimeSide.SERVER);
        manager.initialize();
        manager.initialize();
        manager.reload();
        check(calls.get() == 1);
        check(manager.status("htk:antiboom").state() == ModuleState.ENABLED);
    }

    public static void startupOnlyCannotBeDisabled(Function<Runnable, HtkModule> factory) {
        ModuleManager manager = manager(factory.apply(() -> { }), ModuleRuntimeSide.CLIENT);
        manager.initialize();
        ModuleManager.ModuleActionResult result = manager.setEnabled("htk:antiboom", false);
        check(!result.applied() && result.restartRequired());
        check(manager.status("htk:antiboom").state() == ModuleState.ENABLED);
    }

    public static void initializationFailureFailsFast(Function<Runnable, HtkModule> factory) {
        final IllegalStateException failure = new IllegalStateException("protection initialization failed");
        ModuleManager manager = manager(factory.apply(() -> { throw failure; }), ModuleRuntimeSide.SERVER);
        try {
            manager.initialize();
        } catch (ModuleManager.ModuleInitializationException expected) {
            check(expected.getCause() == failure);
            check(manager.status("htk:antiboom").state() == ModuleState.FAILED);
            check(manager.status("htk:antiboom").failure() == failure);
            return;
        }
        throw new AssertionError("Protection initialization failure was silently accepted");
    }

    public static void linkageFailureFailsFast(Function<Runnable, HtkModule> factory) {
        final NoClassDefFoundError failure = new NoClassDefFoundError("protection dependency");
        ModuleManager manager = manager(factory.apply(() -> { throw failure; }), ModuleRuntimeSide.SERVER);
        try {
            manager.initialize();
        } catch (ModuleManager.ModuleInitializationException expected) {
            check(expected.getCause() == failure);
            check(manager.status("htk:antiboom").state() == ModuleState.FAILED);
            return;
        }
        throw new AssertionError("Protection linkage failure was silently accepted");
    }

    private static ModuleManager manager(HtkModule module, ModuleRuntimeSide side) {
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(module);
        Logger logger = Logger.getLogger("HToolKits.ProtectionLifecycleTest." + System.nanoTime());
        logger.setLevel(Level.OFF);
        return new ModuleManager(registry, side, logger, Collections.<Class<?>, Object>emptyMap());
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Protection lifecycle contract failed");
    }
}
