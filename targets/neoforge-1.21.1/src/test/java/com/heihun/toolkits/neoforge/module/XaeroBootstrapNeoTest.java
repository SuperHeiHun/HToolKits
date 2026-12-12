package com.heihun.toolkits.neoforge.module;

import com.heihun.toolkits.module.XaeroBootstrapAudit;
import org.junit.jupiter.api.Test;

class XaeroBootstrapNeoTest {
    @Test void callbackOwnership() throws Exception { XaeroBootstrapAudit.modern(getClass().getClassLoader()); }
}
