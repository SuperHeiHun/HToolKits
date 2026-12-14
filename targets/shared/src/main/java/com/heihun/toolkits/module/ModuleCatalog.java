package com.heihun.toolkits.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Stable descriptions used by the optional configuration status view. */
public final class ModuleCatalog {
    private static final List<ModuleDescriptor> BUILT_INS;

    static {
        List<ModuleDescriptor> modules = new ArrayList<ModuleDescriptor>();
        modules.add(ModuleDescriptor.of("htk:gamma", "Gamma", "Brightness controls", "1.0.0",
                ModuleSide.CLIENT, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE));
        modules.add(ModuleDescriptor.of("htk:night_vision", "Night Vision", "Client visual night vision", "1.0.0",
                ModuleSide.CLIENT, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE));
        modules.add(ModuleDescriptor.of(NoFogModule.ID, "No Fog", "Client fog removal", "1.0.0",
                ModuleSide.CLIENT, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE));
        modules.add(ModuleDescriptor.of(BlockOutlineModule.ID, "Block Outline", "Selected block outline color", "1.0.0",
                ModuleSide.CLIENT, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE));
        modules.add(ModuleDescriptor.of("htk:particle_control", "Particle Control", "Local effect particle filter", "1.0.0",
                ModuleSide.CLIENT, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE));
        modules.add(ModuleDescriptor.of("htk:freelook", "FreeLook", "Independent camera", "1.0.0",
                ModuleSide.CLIENT, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE));
        modules.add(ModuleDescriptor.of("htk:tab_tps", "TabTPS", "Client and server telemetry", "1.0.0",
                ModuleSide.COMMON, ModuleLifecycle.RUNTIME, ModuleFailurePolicy.ISOLATABLE));
        modules.add(ModuleDescriptor.of("htk:xaero", "Xaero", "Optional map bridge", "1.0.0",
                ModuleSide.CLIENT, ModuleLifecycle.STARTUP_ONLY, ModuleFailurePolicy.ISOLATABLE));
        modules.add(ModuleDescriptor.of("htk:antiboom", "AntiBoom", "Explosion protection", "1.0.0",
                ModuleSide.COMMON, ModuleLifecycle.STARTUP_ONLY, ModuleFailurePolicy.PROTECTION_CRITICAL));
        BUILT_INS = Collections.unmodifiableList(modules);
    }

    private ModuleCatalog() { }

    public static List<ModuleDescriptor> builtIns() { return BUILT_INS; }

    /** Forge 1.12.2-only module; modern targets must not expose a placeholder for it. */
    public static List<ModuleDescriptor> legacyBuiltIns() {
        List<ModuleDescriptor> result = new ArrayList<ModuleDescriptor>(BUILT_INS);
        result.add(ModuleDescriptor.of("htk:no_unicode", "No Unicode", "Legacy font policy", "1.0.0",
                ModuleSide.CLIENT, ModuleLifecycle.STARTUP_ONLY, ModuleFailurePolicy.ISOLATABLE));
        return Collections.unmodifiableList(result);
    }

    public static ModuleDescriptor find(String id) {
        for (ModuleDescriptor descriptor : BUILT_INS) {
            if (descriptor.id().equals(id)) return descriptor;
        }
        return null;
    }
}
