package com.heihun.toolkits.legacy;

import com.heihun.toolkits.module.HtkModule;
import com.heihun.toolkits.module.ModuleContext;
import com.heihun.toolkits.module.ModuleDescriptor;
import com.heihun.toolkits.module.ModuleFailurePolicy;
import com.heihun.toolkits.module.ModuleLifecycle;
import com.heihun.toolkits.module.ModuleSide;

/** Runtime gate for the existing legacy local effect-particle metadata filter. */
final class ParticleControlLifecycleModule implements HtkModule {
    private static final ModuleDescriptor DESCRIPTOR = ModuleDescriptor.of("htk:particle_control", "Particle Control",
            "Local effect particle filter", "1.0.0", ModuleSide.CLIENT, ModuleLifecycle.RUNTIME,
            ModuleFailurePolicy.ISOLATABLE);

    @Override public ModuleDescriptor descriptor() { return DESCRIPTOR; }
    @Override public void initialize(ModuleContext context) { }
}
