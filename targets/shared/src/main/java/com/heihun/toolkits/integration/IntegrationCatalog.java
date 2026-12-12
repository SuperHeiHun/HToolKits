package com.heihun.toolkits.integration;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Optional integrations known to HToolKits; probes remain target-owned. */
public final class IntegrationCatalog {
    private static final List<IntegrationDescriptor> BUILT_INS = Collections.unmodifiableList(Arrays.asList(
            new IntegrationDescriptor("htk:yacl", "YACL", "yet_another_config_lib_v3", IntegrationSide.CLIENT),
            new IntegrationDescriptor("htk:xaero", "Xaero World Map", "xaeroworldmap", IntegrationSide.CLIENT),
            new IntegrationDescriptor("htk:iris", "Iris", "iris", IntegrationSide.CLIENT),
            new IntegrationDescriptor("htk:oculus", "Oculus", "oculus", IntegrationSide.CLIENT)));

    private IntegrationCatalog() { }

    public static List<IntegrationDescriptor> builtIns() { return BUILT_INS; }
}
