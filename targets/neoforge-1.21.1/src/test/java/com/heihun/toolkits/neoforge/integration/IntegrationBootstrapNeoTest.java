package com.heihun.toolkits.neoforge.integration;

import com.heihun.toolkits.integration.IntegrationBootstrapAudit;
import org.junit.jupiter.api.Test;

class IntegrationBootstrapNeoTest {
    @Test void loaderOwnedOptionalDiscovery() throws Exception {
        IntegrationBootstrapAudit.modern(getClass().getClassLoader(), "net/neoforged/fml/ModList");
    }
}
