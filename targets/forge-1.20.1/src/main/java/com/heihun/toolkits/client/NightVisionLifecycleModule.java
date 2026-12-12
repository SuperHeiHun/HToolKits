package com.heihun.toolkits.client;

import com.heihun.toolkits.module.HtkModule;
import com.heihun.toolkits.module.ModuleContext;
import com.heihun.toolkits.module.ModuleDescriptor;
import com.heihun.toolkits.module.ModuleFailurePolicy;
import com.heihun.toolkits.module.ModuleLifecycle;
import com.heihun.toolkits.module.ModuleSide;

/** Runtime gate for existing vanilla and optional shader night-vision hooks. */
final class NightVisionLifecycleModule implements HtkModule {
    private static final ModuleDescriptor DESCRIPTOR = ModuleDescriptor.of("htk:night_vision", "Night Vision",
            "Client visual night vision", "1.0.0", ModuleSide.CLIENT, ModuleLifecycle.RUNTIME,
            ModuleFailurePolicy.ISOLATABLE);

    @Override public ModuleDescriptor descriptor() { return DESCRIPTOR; }
    @Override public void initialize(ModuleContext context) { ClientState.loadConfig(); }
    @Override public void reload(ModuleContext context) { ClientState.loadConfig(); }
}
