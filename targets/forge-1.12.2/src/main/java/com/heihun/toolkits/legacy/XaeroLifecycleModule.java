package com.heihun.toolkits.legacy;

import com.heihun.toolkits.module.HtkModule;
import com.heihun.toolkits.module.ModuleContext;
import com.heihun.toolkits.module.ModuleDescriptor;
import com.heihun.toolkits.module.ModuleFailurePolicy;
import com.heihun.toolkits.module.ModuleLifecycle;
import com.heihun.toolkits.module.ModuleSide;

/** Startup-only owner for optional Xaero click-hook callbacks. */
final class XaeroLifecycleModule implements HtkModule {
    private static final ModuleDescriptor DESCRIPTOR = ModuleDescriptor.of("htk:xaero", "Xaero",
            "Optional map bridge", "1.0.0", ModuleSide.CLIENT, ModuleLifecycle.STARTUP_ONLY,
            ModuleFailurePolicy.ISOLATABLE);
    private final Runnable initialization;

    XaeroLifecycleModule(Runnable initialization) {
        if (initialization == null) throw new IllegalArgumentException("Xaero initialization callback is required");
        this.initialization = initialization;
    }
    @Override public ModuleDescriptor descriptor() { return DESCRIPTOR; }
    @Override public void initialize(ModuleContext context) { initialization.run(); }
}
