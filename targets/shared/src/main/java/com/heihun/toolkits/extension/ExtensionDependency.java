package com.heihun.toolkits.extension;

import com.heihun.toolkits.module.ModuleVersion;
import java.util.regex.Pattern;

/** Required extension dependency; optional dependencies are deliberately not part of this experiment. */
public final class ExtensionDependency {
    private static final Pattern ID = Pattern.compile("htkext:[a-z0-9][a-z0-9_.-]*");
    private final String extensionId;
    private final String minimumVersion;

    public ExtensionDependency(String extensionId, String minimumVersion) {
        if (extensionId == null || !ID.matcher(extensionId).matches() || minimumVersion == null)
            throw new IllegalArgumentException("Extension dependency identity and version are required");
        this.extensionId = extensionId;
        this.minimumVersion = minimumVersion;
        ModuleVersion.parse(minimumVersion);
    }

    public String extensionId() { return extensionId; }
    public String minimumVersion() { return minimumVersion; }

}
