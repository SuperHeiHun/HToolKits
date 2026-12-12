package com.heihun.toolkits.module;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Contracts use each Target's real adapter with a harmless callback, no game runtime. */
public final class XaeroLifecycleContracts {
    private XaeroLifecycleContracts() { }

    public static void initializesOnceAndDoesNotRegisterAgainOnReload(Function<Runnable, HtkModule> factory) {
        AtomicInteger calls = new AtomicInteger();
        HtkModule module = factory.apply(calls::incrementAndGet);
        check(module.descriptor().id().equals("htk:xaero"));
        check(module.descriptor().side() == ModuleSide.CLIENT);
        check(module.descriptor().lifecycle() == ModuleLifecycle.STARTUP_ONLY);
        check(module.descriptor().failurePolicy() == ModuleFailurePolicy.ISOLATABLE);
        ModuleManager manager = manager(module, ModuleRuntimeSide.CLIENT);
        manager.initialize();
        manager.initialize();
        manager.reload();
        manager.reload();
        check(calls.get() == 1);
        check(manager.status("htk:xaero").state() == ModuleState.ENABLED);
        manager.shutdown();
        manager.shutdown();
        check(calls.get() == 1);
    }

    public static void refusesRuntimeUnload(Function<Runnable, HtkModule> factory) {
        AtomicInteger calls = new AtomicInteger();
        ModuleManager manager = manager(factory.apply(calls::incrementAndGet), ModuleRuntimeSide.CLIENT);
        manager.initialize();
        ModuleManager.ModuleActionResult result = manager.setEnabled("htk:xaero", false);
        check(!result.applied() && result.restartRequired());
        check(manager.requiresRestart("htk:xaero"));
        check(manager.status("htk:xaero").state() == ModuleState.ENABLED);
        check(manager.setEnabled("htk:xaero", true).applied());
        manager.reload();
        check(calls.get() == 1);
    }

    public static void isolatesFailure(Function<Runnable, HtkModule> factory, final Throwable error) {
        AtomicInteger attempts = new AtomicInteger();
        HtkModule broken = factory.apply(() -> {
            attempts.incrementAndGet();
            if (error instanceof LinkageError) throw (LinkageError) error;
            throw (RuntimeException) error;
        });
        ModuleManager manager = manager(broken, ModuleRuntimeSide.CLIENT);
        manager.initialize();
        check(manager.status("htk:xaero").state() == ModuleState.FAILED);
        check(manager.status("htk:xaero").failure() == error);
        check(manager.status("htk:unrelated").state() == ModuleState.ENABLED);
        manager.reload();
        manager.initialize();
        ModuleManager.ModuleActionResult result = manager.setEnabled("htk:xaero", true);
        check(!result.applied() && result.restartRequired());
        check(attempts.get() == 1);
    }

    public static void neverRunsOnServer(Function<Runnable, HtkModule> factory) {
        AtomicInteger calls = new AtomicInteger();
        ModuleManager manager = manager(factory.apply(calls::incrementAndGet), ModuleRuntimeSide.SERVER);
        manager.initialize();
        check(manager.status("htk:xaero").state() == ModuleState.DISABLED);
        check(!manager.setEnabled("htk:xaero", true).applied());
        check(calls.get() == 0);
    }

    public static void rejectsMissingCallback(Function<Runnable, HtkModule> factory) {
        try {
            factory.apply(null);
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Xaero adapter must require an initialization callback");
    }

    private static ModuleManager manager(HtkModule module, ModuleRuntimeSide side) {
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(module);
        registry.register(new HtkModule() {
            @Override public ModuleDescriptor descriptor() {
                return ModuleDescriptor.of("htk:unrelated", "Unrelated", "Test module", "1.0.0",
                        ModuleSide.COMMON, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE);
            }
            @Override public void initialize(ModuleContext context) { }
        });
        Logger logger = Logger.getLogger("HToolKits.XaeroLifecycleTest." + System.nanoTime());
        logger.setLevel(Level.OFF);
        return new ModuleManager(registry, side, logger, Collections.<Class<?>, Object>emptyMap());
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Xaero lifecycle contract failed");
    }
}
