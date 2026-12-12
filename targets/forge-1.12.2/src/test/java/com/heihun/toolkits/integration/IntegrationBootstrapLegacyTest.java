package com.heihun.toolkits.integration;

import org.junit.Test;

public class IntegrationBootstrapLegacyTest {
    @Test public void loaderOwnedXaeroDiscovery() throws Exception {
        IntegrationBootstrapAudit.legacy(getClass().getClassLoader());
    }
}
