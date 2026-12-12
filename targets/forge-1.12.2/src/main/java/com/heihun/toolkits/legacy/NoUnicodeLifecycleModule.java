package com.heihun.toolkits.legacy;

import com.heihun.toolkits.module.HtkModule;
import com.heihun.toolkits.module.ModuleContext;
import com.heihun.toolkits.module.ModuleDescriptor;
import com.heihun.toolkits.module.ModuleFailurePolicy;
import com.heihun.toolkits.module.ModuleLifecycle;
import com.heihun.toolkits.module.ModuleSide;

/** Startup-only owner for the already-registered legacy LanguageManager transformer. */
final class NoUnicodeLifecycleModule implements HtkModule {
    private static final ModuleDescriptor DESCRIPTOR = ModuleDescriptor.of("htk:no_unicode", "No Unicode",
            "Legacy font policy", "1.0.0", ModuleSide.CLIENT, ModuleLifecycle.STARTUP_ONLY,
            ModuleFailurePolicy.ISOLATABLE);

    @Override public ModuleDescriptor descriptor() { return DESCRIPTOR; }

    @Override public void initialize(ModuleContext context) {
        // LanguageManagerTransformer is registered by LegacyLoadingPlugin before this client bootstrap.
        // The module records ownership; it must not pretend that a core transformer can be unloaded.
    }
}
