package com.heihun.toolkits.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Immutable identity and lifecycle policy for one internal module. */
public final class ModuleDescriptor {
    private static final Pattern ID = Pattern.compile("htk:[a-z0-9][a-z0-9_.-]*");
    private final String id;
    private final String name;
    private final String description;
    private final ModuleVersion version;
    private final ModuleSide side;
    private final ModuleLifecycle lifecycle;
    private final ModuleFailurePolicy failurePolicy;
    private final List<ModuleDependency> dependencies;

    public ModuleDescriptor(String id, String name, String description, String version, ModuleSide side,
                            ModuleLifecycle lifecycle, ModuleFailurePolicy failurePolicy,
                            List<ModuleDependency> dependencies) {
        validateId(id);
        this.id = id;
        this.name = requireText(name, "Module name");
        this.description = requireText(description, "Module description");
        this.version = ModuleVersion.parse(version);
        if (side == null || lifecycle == null || failurePolicy == null || dependencies == null)
            throw new IllegalArgumentException("Module policy and dependencies are required");
        this.side = side;
        this.lifecycle = lifecycle;
        this.failurePolicy = failurePolicy;
        List<ModuleDependency> copy = new ArrayList<ModuleDependency>();
        Set<String> ids = new HashSet<String>();
        for (ModuleDependency dependency : dependencies) {
            if (dependency == null) throw new IllegalArgumentException("Null module dependency");
            if (id.equals(dependency.moduleId())) throw new IllegalArgumentException("A module cannot depend on itself: " + id);
            if (!ids.add(dependency.moduleId())) throw new IllegalArgumentException("Duplicate dependency: " + dependency.moduleId());
            copy.add(dependency);
        }
        this.dependencies = Collections.unmodifiableList(copy);
    }

    public static ModuleDescriptor of(String id, String name, String description, String version, ModuleSide side,
                                      ModuleLifecycle lifecycle, ModuleFailurePolicy failurePolicy) {
        return new ModuleDescriptor(id, name, description, version, side, lifecycle, failurePolicy,
                Collections.<ModuleDependency>emptyList());
    }

    static void validateId(String value) {
        if (value == null || !ID.matcher(value).matches())
            throw new IllegalArgumentException("Module ID must use htk:<lowercase_id>: " + value);
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(label + " is required");
        return value.trim();
    }

    public String id() { return id; }
    public String name() { return name; }
    public String description() { return description; }
    public ModuleVersion version() { return version; }
    public ModuleSide side() { return side; }
    public ModuleLifecycle lifecycle() { return lifecycle; }
    public ModuleFailurePolicy failurePolicy() { return failurePolicy; }
    public List<ModuleDependency> dependencies() { return dependencies; }
}
