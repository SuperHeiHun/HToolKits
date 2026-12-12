package com.heihun.toolkits.client;

import com.heihun.toolkits.module.HtkModule;
import com.heihun.toolkits.module.ModuleContext;
import com.heihun.toolkits.module.ModuleDescriptor;
import com.heihun.toolkits.module.ModuleFailurePolicy;
import com.heihun.toolkits.module.ModuleLifecycle;
import com.heihun.toolkits.module.ModuleSide;

/** Runtime gate for the existing camera frontend and already-installed FreeLook mixins. */
final class FreeLookLifecycleModule implements HtkModule {
    private static final ModuleDescriptor DESCRIPTOR = ModuleDescriptor.of("htk:freelook", "FreeLook",
            "Independent camera", "1.0.0", ModuleSide.CLIENT, ModuleLifecycle.RUNTIME,
            ModuleFailurePolicy.ISOLATABLE);
    @Override public ModuleDescriptor descriptor() { return DESCRIPTOR; }
    @Override public void initialize(ModuleContext context) { }
}
