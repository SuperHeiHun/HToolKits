package com.heihun.toolkits.legacy;

import com.heihun.toolkits.legacy.antiboom.AntiBoomHook;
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

import java.io.File;
import java.util.Collections;
import java.util.logging.Logger;

/** Legacy common bootstrap for the protection hook installed on both Loader sides. */
public final class LegacyCommonModuleBootstrap {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Modules.Legacy.Common");
    private static ModuleManager manager;

    private LegacyCommonModuleBootstrap() { }

    public static synchronized void initialize(final File configDirectory) {
        if (manager != null) return;
        if (configDirectory == null) throw new IllegalArgumentException("AntiBoom config directory is required");
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new AntiBoomLifecycleModule(() -> AntiBoomHook.init(configDirectory)));
        manager = new ModuleManager(registry, ModuleRuntimeSide.SERVER, LOGGER, Collections.emptyMap());
        manager.initialize();
        BuiltinModuleRuntime.attach(manager);
    }

    static ModuleManager managerForTests() { return manager; }

    static final class AntiBoomLifecycleModule implements HtkModule {
        private static final ModuleDescriptor DESCRIPTOR = ModuleDescriptor.of("htk:antiboom", "AntiBoom",
                "Explosion protection", "1.0.0", ModuleSide.COMMON, ModuleLifecycle.STARTUP_ONLY,
                ModuleFailurePolicy.PROTECTION_CRITICAL);
        private final Runnable initialization;

        AntiBoomLifecycleModule(Runnable initialization) {
            if (initialization == null) throw new IllegalArgumentException("AntiBoom initialization callback is required");
            this.initialization = initialization;
        }

        @Override public ModuleDescriptor descriptor() { return DESCRIPTOR; }
        @Override public void initialize(ModuleContext context) { initialization.run(); }
    }
}
