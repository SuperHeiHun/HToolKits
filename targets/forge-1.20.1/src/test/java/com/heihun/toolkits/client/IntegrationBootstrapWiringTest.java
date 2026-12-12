package com.heihun.toolkits.client;

import com.heihun.toolkits.integration.IntegrationBootstrapAudit;
import org.junit.jupiter.api.Test;

class IntegrationBootstrapWiringTest {
    @Test void loaderOwnedOptionalDiscovery() throws Exception {
        IntegrationBootstrapAudit.modern(getClass().getClassLoader(), "net/minecraftforge/fml/ModList");
    }
}
