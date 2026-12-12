package com.heihun.toolkits.legacy;

import com.heihun.toolkits.module.HtkModule;
import com.heihun.toolkits.module.ModuleDescriptor;
import com.heihun.toolkits.module.ModuleFailurePolicy;
import com.heihun.toolkits.module.ModuleLifecycle;
import com.heihun.toolkits.module.ModuleContext;
import com.heihun.toolkits.module.ModuleSide;
import java.nio.file.Path;

/** Gamma behavior can be gated at runtime even though its transformer is startup-only. */
final class GammaLifecycleModule implements HtkModule {
    private static final ModuleDescriptor DESCRIPTOR = ModuleDescriptor.of("htk:gamma", "Gamma",
            "Brightness controls", "1.0.0", ModuleSide.CLIENT, ModuleLifecycle.RUNTIME,
            ModuleFailurePolicy.ISOLATABLE);

    @Override public ModuleDescriptor descriptor() { return DESCRIPTOR; }
    private final Path configFile;
    GammaLifecycleModule(Path configFile) { this.configFile = configFile; }
    @Override public void initialize(ModuleContext context) { LegacyState.load(configFile); }
}
