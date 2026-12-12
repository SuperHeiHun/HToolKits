package com.heihun.toolkits.integration;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Optional integrations known to HToolKits; probes remain target-owned. */
public final class IntegrationCatalog {
    private static final List<IntegrationDescriptor> BUILT_INS = Collections.unmodifiableList(Arrays.asList(
            new IntegrationDescriptor("htk:yacl", "YACL", "yet_another_config_lib_v3", IntegrationSide.CLIENT, "[3.6.6,4)"),
            new IntegrationDescriptor("htk:xaero", "Xaero World Map", "xaeroworldmap", IntegrationSide.CLIENT, "[1.0,)"),
            new IntegrationDescriptor("htk:iris", "Iris", "iris", IntegrationSide.CLIENT, "[1.0,)"),
            new IntegrationDescriptor("htk:oculus", "Oculus", "oculus", IntegrationSide.CLIENT, "[1.0,)")));

    private IntegrationCatalog() { }

    public static List<IntegrationDescriptor> builtIns() { return BUILT_INS; }

    public static List<IntegrationDescriptor> forLoader(IntegrationLoader loader) {
        if (loader == null) throw new IllegalArgumentException("Integration Loader target is required");
        List<IntegrationDescriptor> result = new java.util.ArrayList<IntegrationDescriptor>();
        for (IntegrationDescriptor descriptor : BUILT_INS) {
            boolean supported = descriptor.id().equals("htk:xaero")
                    || (descriptor.id().equals("htk:yacl") && loader != IntegrationLoader.FORGE_1_12_2)
                    || (descriptor.id().equals("htk:oculus") && loader == IntegrationLoader.FORGE_1_20_1)
                    || (descriptor.id().equals("htk:iris") && loader == IntegrationLoader.NEOFORGE_1_21_1);
            if (supported) result.add(descriptor);
        }
        return Collections.unmodifiableList(result);
    }
}
