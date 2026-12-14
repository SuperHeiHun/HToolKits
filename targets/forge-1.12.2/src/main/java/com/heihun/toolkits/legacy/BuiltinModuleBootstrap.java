package com.heihun.toolkits.legacy;

import com.heihun.toolkits.module.BuiltinModuleRuntime;
import com.heihun.toolkits.module.ModuleManager;
import com.heihun.toolkits.module.ModuleRegistry;
import com.heihun.toolkits.module.ModuleRuntimeSide;

import java.nio.file.Path;
import java.util.Collections;
import java.util.logging.Logger;

/** Legacy client bootstrap for the incrementally migrated built-in module set. */
public final class BuiltinModuleBootstrap {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Modules.Legacy");
    private static ModuleManager manager;

    private BuiltinModuleBootstrap() { }

    public static synchronized void initialize(Path configFile) {
        if (manager != null) return;
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new GammaLifecycleModule(configFile));
        registry.register(new NightVisionLifecycleModule());
        registry.register(new com.heihun.toolkits.module.NoFogModule());
        registry.register(new com.heihun.toolkits.module.BlockOutlineModule());
        registry.register(new ParticleControlLifecycleModule());
        registry.register(new FreeLookLifecycleModule());
        registry.register(new TabTpsLifecycleModule());
        registry.register(new XaeroLifecycleModule(LegacyClientEvents::configureXaero));
        registry.register(new NoUnicodeLifecycleModule());
        manager = new ModuleManager(registry, ModuleRuntimeSide.CLIENT, LOGGER, Collections.emptyMap());
        manager.initialize();
        BuiltinModuleRuntime.attach(manager);
    }

    static ModuleManager managerForTests() { return manager; }
}
