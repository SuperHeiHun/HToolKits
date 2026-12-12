package com.heihun.toolkits.extension;

import org.junit.jupiter.api.Test;

class ExtensionBootstrapWiringTest {
    @Test void normalForgeShutdownOwnership() throws Exception {
        ExtensionBootstrapAudit.modern(getClass().getClassLoader(),
                "net/minecraftforge/eventbus/api/IEventBus", "com/heihun/toolkits/extension/ExtensionRuntime");
    }
}
