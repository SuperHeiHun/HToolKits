package com.heihun.toolkits.integration;

/** Target adapter probe. The implementation may call a Loader ModList, but the core cannot. */
public interface IntegrationProbe {
    ProbeResult probe(IntegrationDescriptor descriptor) throws Exception;
    void initialize(IntegrationDescriptor descriptor) throws Exception;
}
