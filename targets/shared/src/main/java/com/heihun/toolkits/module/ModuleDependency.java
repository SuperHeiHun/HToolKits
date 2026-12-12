package com.heihun.toolkits.module;

/** A dependency on another HToolKits module with a minimum inclusive version. */
public final class ModuleDependency {
    private final String moduleId;
    private final ModuleVersion minimumVersion;
    private final boolean optional;

    public ModuleDependency(String moduleId, String minimumVersion, boolean optional) {
        ModuleDescriptor.validateId(moduleId);
        this.moduleId = moduleId;
        this.minimumVersion = ModuleVersion.parse(minimumVersion);
        this.optional = optional;
    }

    public String moduleId() { return moduleId; }
    public ModuleVersion minimumVersion() { return minimumVersion; }
    public boolean optional() { return optional; }
}
