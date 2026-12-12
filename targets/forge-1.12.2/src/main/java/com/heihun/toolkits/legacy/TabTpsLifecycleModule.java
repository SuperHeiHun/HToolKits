package com.heihun.toolkits.legacy;

import com.heihun.toolkits.module.HtkModule;
import com.heihun.toolkits.module.ModuleContext;
import com.heihun.toolkits.module.ModuleDescriptor;
import com.heihun.toolkits.module.ModuleFailurePolicy;
import com.heihun.toolkits.module.ModuleLifecycle;
import com.heihun.toolkits.module.ModuleSide;

/** Runtime gate for the legacy TabTPS client display and telemetry consumer. */
final class TabTpsLifecycleModule implements HtkModule {
    private static final ModuleDescriptor DESCRIPTOR = ModuleDescriptor.of("htk:tab_tps", "TabTPS",
            "Client and server telemetry", "1.0.0", ModuleSide.COMMON, ModuleLifecycle.RUNTIME,
            ModuleFailurePolicy.ISOLATABLE);
    @Override public ModuleDescriptor descriptor() { return DESCRIPTOR; }
    @Override public void initialize(ModuleContext context) { }
}
