package com.heihun.toolkits;

import com.heihun.toolkits.antiboom.AntiBoomServer;
import com.heihun.toolkits.module.BuiltinModuleRuntime;
import com.heihun.toolkits.module.HtkModule;
import com.heihun.toolkits.module.ModuleContext;
import com.heihun.toolkits.module.ModuleDescriptor;
import com.heihun.toolkits.module.ModuleFailurePolicy;
import com.heihun.toolkits.module.ModuleLifecycle;
import com.heihun.toolkits.module.ModuleManager;
import com.heihun.toolkits.module.ModuleRegistry;
import com.heihun.toolkits.module.ModuleRuntimeSide;
import com.heihun.toolkits.module.ModuleSide;

import java.util.Collections;
import java.util.logging.Logger;

/** NeoForge common bootstrap for protection modules that must remain active on both sides. */
public final class CommonModuleBootstrap {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Modules.NeoForge.Common");
    private static ModuleManager manager;

    private CommonModuleBootstrap() { }

    public static synchronized void initialize() {
        if (manager != null) return;
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new AntiBoomLifecycleModule(AntiBoomServer::init));
        manager = new ModuleManager(registry, ModuleRuntimeSide.SERVER, LOGGER, Collections.emptyMap());
        manager.initialize();
        BuiltinModuleRuntime.attach(manager);
    }

    static ModuleManager managerForTests() { return manager; }

    private static final class AntiBoomLifecycleModule implements HtkModule {
        private static final ModuleDescriptor DESCRIPTOR = ModuleDescriptor.of("htk:antiboom", "AntiBoom",
                "Explosion protection", "1.0.0", ModuleSide.COMMON, ModuleLifecycle.STARTUP_ONLY,
                ModuleFailurePolicy.PROTECTION_CRITICAL);
        private final Runnable initialization;

        private AntiBoomLifecycleModule(Runnable initialization) {
            if (initialization == null) throw new IllegalArgumentException("AntiBoom initialization callback is required");
            this.initialization = initialization;
        }

        @Override public ModuleDescriptor descriptor() { return DESCRIPTOR; }
        @Override public void initialize(ModuleContext context) { initialization.run(); }
    }
}
