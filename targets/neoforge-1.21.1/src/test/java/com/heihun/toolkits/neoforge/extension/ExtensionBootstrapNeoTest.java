package com.heihun.toolkits.neoforge.extension;

import com.heihun.toolkits.extension.ExtensionBootstrapAudit;
import org.junit.jupiter.api.Test;

class ExtensionBootstrapNeoTest {
    @Test void normalNeoForgeShutdownOwnership() throws Exception {
        ExtensionBootstrapAudit.modern(getClass().getClassLoader(),
                "net/neoforged/bus/api/IEventBus", "com/heihun/toolkits/extension/ExtensionRuntime");
    }
}
