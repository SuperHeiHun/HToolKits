package com.heihun.toolkits.extension;

import com.heihun.toolkits.module.ModuleVersion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Immutable experimental extension identity; it contains no Loader or Minecraft types. */
public final class ExtensionDescriptor {
    private static final Pattern ID = Pattern.compile("htkext:[a-z0-9][a-z0-9_.-]*");
    private final String id;
    private final String name;
    private final String description;
    private final ModuleVersion version;
    private final ModuleVersion minimumHostVersion;
    private final ExtensionSide side;
    private final ExtensionLifecycle lifecycle;
    private final List<ExtensionDependency> dependencies;

    public ExtensionDescriptor(String id, String name, String description, String version, String minimumHostVersion,
                               ExtensionSide side, ExtensionLifecycle lifecycle, List<ExtensionDependency> dependencies) {
        if (id == null || !ID.matcher(id).matches()) throw new IllegalArgumentException("Invalid extension ID: " + id);
        if (name == null || name.trim().isEmpty() || description == null || description.trim().isEmpty()
                || minimumHostVersion == null || side == null || lifecycle == null || dependencies == null)
            throw new IllegalArgumentException("Extension identity and policy are required");
        this.id = id;
        this.name = name.trim();
        this.description = description.trim();
        this.version = ModuleVersion.parse(version);
        this.minimumHostVersion = ModuleVersion.parse(minimumHostVersion);
        this.side = side;
        this.lifecycle = lifecycle;
        List<ExtensionDependency> copy = new ArrayList<ExtensionDependency>();
        Set<String> ids = new HashSet<String>();
        for (ExtensionDependency dependency : dependencies) {
            if (dependency == null || !ids.add(dependency.extensionId())) throw new IllegalArgumentException("Duplicate extension dependency");
            if (id.equals(dependency.extensionId())) throw new IllegalArgumentException("Extension cannot depend on itself");
            copy.add(dependency);
        }
        this.dependencies = Collections.unmodifiableList(copy);
    }

    public String id() { return id; }
    public String name() { return name; }
    public String description() { return description; }
    public ModuleVersion version() { return version; }
    public ModuleVersion minimumHostVersion() { return minimumHostVersion; }
    public ExtensionSide side() { return side; }
    public ExtensionLifecycle lifecycle() { return lifecycle; }
    public List<ExtensionDependency> dependencies() { return dependencies; }
}
