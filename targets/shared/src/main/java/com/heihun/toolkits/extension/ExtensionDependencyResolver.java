package com.heihun.toolkits.extension;

import com.heihun.toolkits.module.ModuleVersion;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Deterministic dependency and host/side validation for the experimental SPI. */
public final class ExtensionDependencyResolver {
    private ExtensionDependencyResolver() { }

    public static List<String> resolve(Map<String, HtkExtension> extensions, String hostVersion, ExtensionSide side) {
        ModuleVersion host = ModuleVersion.parse(hostVersion);
        List<String> result = new ArrayList<String>();
        Set<String> visiting = new HashSet<String>();
        Set<String> visited = new HashSet<String>();
        for (String id : extensions.keySet()) visit(id, extensions, host, side, visiting, visited, result);
        return result;
    }

    /** Resolves one root and its required dependencies so one bad extension cannot hide unrelated roots. */
    public static List<String> resolveOne(String id, Map<String, HtkExtension> extensions, String hostVersion,
                                          ExtensionSide side) {
        ModuleVersion host = ModuleVersion.parse(hostVersion);
        List<String> result = new ArrayList<String>();
        visit(id, extensions, host, side, new HashSet<String>(), new HashSet<String>(), result);
        return result;
    }

    private static void visit(String id, Map<String, HtkExtension> extensions, ModuleVersion host, ExtensionSide side,
                               Set<String> visiting, Set<String> visited, List<String> result) {
        if (visited.contains(id)) return;
        if (!visiting.add(id)) throw new IllegalArgumentException("Extension dependency cycle includes " + id);
        HtkExtension extension = extensions.get(id);
        if (extension == null) throw new IllegalArgumentException("Missing extension " + id);
        ExtensionDescriptor descriptor = extension.descriptor();
        if (descriptor.minimumHostVersion().compareTo(host) > 0)
            throw new IllegalArgumentException("Extension requires newer HToolKits: " + id);
        if (descriptor.side() != ExtensionSide.COMMON && descriptor.side() != side)
            throw new IllegalArgumentException("Extension is not available on this side: " + id);
        for (ExtensionDependency dependency : descriptor.dependencies()) {
            HtkExtension target = extensions.get(dependency.extensionId());
            if (target == null) throw new IllegalArgumentException("Missing extension dependency " + dependency.extensionId());
            if (target.descriptor().version().compareTo(ModuleVersion.parse(dependency.minimumVersion())) < 0)
                throw new IllegalArgumentException("Extension dependency is too old: " + dependency.extensionId());
            visit(dependency.extensionId(), extensions, host, side, visiting, visited, result);
        }
        visiting.remove(id);
        visited.add(id);
        result.add(id);
    }
}
