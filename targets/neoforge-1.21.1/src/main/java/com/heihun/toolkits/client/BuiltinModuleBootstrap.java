package com.heihun.toolkits.client;

import com.heihun.toolkits.module.BuiltinModuleRuntime;
import com.heihun.toolkits.module.HtkModule;
import com.heihun.toolkits.module.ModuleContext;
import com.heihun.toolkits.module.ModuleDescriptor;
import com.heihun.toolkits.module.ModuleManager;
import com.heihun.toolkits.module.ModuleRegistry;
import com.heihun.toolkits.module.ModuleRuntimeSide;

import java.util.Collections;
import java.util.logging.Logger;

/** NeoForge client bootstrap for the incrementally migrated built-in module set. */
public final class BuiltinModuleBootstrap {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Modules.NeoForge");
    private static ModuleManager manager;

    private BuiltinModuleBootstrap() { }

    public static synchronized void initialize(final Runnable xaeroInitialization) {
        if (manager != null) return;
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new GammaLifecycleModule());
        registry.register(new NightVisionLifecycleModule());
        registry.register(new com.heihun.toolkits.module.NoFogModule());
        registry.register(new com.heihun.toolkits.module.BlockOutlineModule());
        registry.register(new ParticleControlLifecycleModule());
        registry.register(new FreeLookLifecycleModule());
        registry.register(new TabTpsLifecycleModule());
        registry.register(new XaeroLifecycleModule(xaeroInitialization));
        manager = new ModuleManager(registry, ModuleRuntimeSide.CLIENT, LOGGER, Collections.emptyMap());
        manager.initialize();
        BuiltinModuleRuntime.attach(manager);
    }

    static ModuleManager managerForTests() { return manager; }

    public static synchronized void reload() {
        if (manager != null) manager.reload();
    }

}
